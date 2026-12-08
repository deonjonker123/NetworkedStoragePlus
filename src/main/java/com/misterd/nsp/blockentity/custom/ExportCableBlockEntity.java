package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.device.DeviceTransfer;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkTicker;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.util.FilterMode;
import com.misterd.nsp.util.NbtMode;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ExportCableBlockEntity extends ConfigurableCableBlockEntity {
    private int cursor;

    public ExportCableBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.EXPORT_CABLE_BE.get(), pos, state);
    }

    @Override
    public boolean hasPriority() {
        return true;
    }

    @Override
    public int tickPriority() {
        return settings.priority();
    }

    @Override
    protected void transfer(ServerLevel level, Network network) {
        ResourceHandler<ItemResource> items = itemHandler();
        ResourceHandler<FluidResource> fluids = fluidHandler();
        long itemBudget = items == null ? 0 : itemBudget();
        long fluidBudget = fluids == null ? 0 : fluidBudget();
        if (itemBudget <= 0 && fluidBudget <= 0) {
            return;
        }
        Map<ItemResource, Long> storedItems = itemBudget > 0 ? network.items().snapshot() : Map.of();
        Map<FluidResource, Long> storedFluids = fluidBudget > 0 ? network.fluids().snapshot() : Map.of();
        List<ExportCableBlockEntity> higher = null;
        for (GridKey key : candidates(storedItems, storedFluids, level.getRandom())) {
            if (key instanceof GridKey.ItemKey item && itemBudget > 0) {
                long amount = exportable(items, storedItems, item.resource(), key, itemBudget);
                if (amount > 0) {
                    if (higher == null) {
                        higher = higherPriority(level, network);
                    }
                    if (!outranked(higher, key)) {
                        itemBudget -= DeviceTransfer.push(items, network.items(), item.resource(), amount);
                    }
                }
            } else if (key instanceof GridKey.FluidKey fluid && fluidBudget > 0) {
                long amount = exportable(fluids, storedFluids, fluid.resource(), key, fluidBudget);
                if (amount > 0) {
                    if (higher == null) {
                        higher = higherPriority(level, network);
                    }
                    if (!outranked(higher, key)) {
                        fluidBudget -= DeviceTransfer.push(fluids, network.fluids(), fluid.resource(), amount);
                    }
                }
            }
            if (itemBudget <= 0 && fluidBudget <= 0) {
                break;
            }
        }
    }

    private <R extends Resource> long exportable(ResourceHandler<R> handler, Map<R, Long> stored, R resource, GridKey key, long budget) {
        long available = stored.getOrDefault(resource, 0L);
        if (available <= 0 || !settings.allows(key, false)) {
            return 0;
        }
        long amount = Math.min(Math.min(budget, available), shortfall(handler, resource, key));
        if (amount <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            return handler.insert(resource, (int) Math.min(amount, Integer.MAX_VALUE), transaction);
        }
    }

    private List<ExportCableBlockEntity> higherPriority(ServerLevel level, Network network) {
        List<ExportCableBlockEntity> higher = new ArrayList<>();
        for (NetworkTicker ticker : network.tickers()) {
            if (ticker.tickPriority() <= settings.priority()) {
                break;
            }
            if (ticker instanceof ExportCableBlockEntity other && !other.isRemoved() && other.isActive(level) && !network.isStorageTarget(other.targetPos())) {
                higher.add(other);
            }
        }
        return higher;
    }

    private static boolean outranked(List<ExportCableBlockEntity> higher, GridKey key) {
        for (ExportCableBlockEntity other : higher) {
            if (other.accepts(key)) {
                return true;
            }
        }
        return false;
    }

    private boolean accepts(GridKey key) {
        if (!settings.allows(key, false)) {
            return false;
        }
        if (key instanceof GridKey.ItemKey item) {
            ResourceHandler<ItemResource> handler = itemHandler();
            return hasRoom(handler, item.resource()) && shortfall(handler, item.resource(), key) > 0;
        }
        if (key instanceof GridKey.FluidKey fluid) {
            ResourceHandler<FluidResource> handler = fluidHandler();
            return hasRoom(handler, fluid.resource()) && shortfall(handler, fluid.resource(), key) > 0;
        }
        return false;
    }

    private <R extends Resource> long shortfall(ResourceHandler<R> handler, R resource, GridKey key) {
        if (!settings.isStocking()) {
            return Long.MAX_VALUE;
        }
        long target = settings.stockFor(key);
        if (target <= 0) {
            return Long.MAX_VALUE;
        }
        return Math.max(0, target - stored(handler, resource));
    }

    private <R extends Resource> long stored(ResourceHandler<R> handler, R resource) {
        long total = 0;
        for (int i = 0; i < handler.size(); i++) {
            R slot = handler.getResource(i);
            if (!slot.isEmpty() && sameResource(slot, resource)) {
                total += handler.getAmountAsLong(i);
            }
        }
        return total;
    }

    private boolean sameResource(Resource stored, Resource resource) {
        if (settings.nbtMode() == NbtMode.IGNORE) {
            if (stored instanceof ItemResource a && resource instanceof ItemResource b) {
                return a.getItem() == b.getItem();
            }
            if (stored instanceof FluidResource a && resource instanceof FluidResource b) {
                return a.getFluid() == b.getFluid();
            }
        }
        return resource.equals(stored);
    }

    private static <R extends Resource> boolean hasRoom(@Nullable ResourceHandler<R> handler, R resource) {
        if (handler == null) {
            return false;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            return handler.insert(resource, 1, transaction) > 0;
        }
    }

    private List<GridKey> candidates(Map<ItemResource, Long> items, Map<FluidResource, Long> fluids, RandomSource random) {
        List<GridKey> candidates = new ArrayList<>();
        if (settings.filterMode() == FilterMode.BLOCK) {
            candidates.addAll(networkKeys(items, fluids));
        } else if (settings.nbtMode() == NbtMode.IGNORE) {
            List<GridKey> stored = networkKeys(items, fluids);
            Set<GridKey> listed = new LinkedHashSet<>();
            for (int i = 0; i < DeviceSettings.FILTER_SLOTS; i++) {
                GridKey filter = settings.filter(i);
                if (filter == null) {
                    continue;
                }
                for (GridKey key : stored) {
                    if (key.sameType(filter)) {
                        listed.add(key);
                    }
                }
            }
            candidates.addAll(listed);
        } else {
            for (int i = 0; i < DeviceSettings.FILTER_SLOTS; i++) {
                GridKey key = settings.filter(i);
                if (key != null) {
                    candidates.add(key);
                }
            }
        }
        if (candidates.isEmpty()) {
            return candidates;
        }
        switch (settings.exportMode()) {
            case ROUND_ROBIN -> {
                int start = cursor % candidates.size();
                Collections.rotate(candidates, -start);
                cursor = start + 1;
            }
            case RANDOM -> {
                for (int i = candidates.size() - 1; i > 0; i--) {
                    Collections.swap(candidates, i, random.nextInt(i + 1));
                }
            }
            case FILL_FIRST -> {
            }
        }
        return candidates;
    }

    private static List<GridKey> networkKeys(Map<ItemResource, Long> items, Map<FluidResource, Long> fluids) {
        List<GridKey> keys = new ArrayList<>(items.size() + fluids.size());
        items.keySet().forEach(resource -> keys.add(new GridKey.ItemKey(resource)));
        fluids.keySet().forEach(resource -> keys.add(new GridKey.FluidKey(resource)));
        return keys;
    }
}