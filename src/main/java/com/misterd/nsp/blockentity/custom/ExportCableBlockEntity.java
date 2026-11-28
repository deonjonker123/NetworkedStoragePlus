package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.device.DeviceTransfer;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkTicker;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.util.FilterMode;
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
import java.util.List;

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
        long itemBudget = itemBudget();
        long fluidBudget = fluidBudget();
        for (GridKey key : candidates(network, level.getRandom())) {
            if (!settings.allows(key, false) || outranked(level, network, key)) {
                continue;
            }
            if (key instanceof GridKey.ItemKey item && items != null && itemBudget > 0) {
                itemBudget -= DeviceTransfer.push(items, network.items(), item.resource(), itemBudget);
            } else if (key instanceof GridKey.FluidKey fluid && fluids != null && fluidBudget > 0) {
                fluidBudget -= DeviceTransfer.push(fluids, network.fluids(), fluid.resource(), fluidBudget);
            }
            if (itemBudget <= 0 && fluidBudget <= 0) {
                break;
            }
        }
    }

    private boolean outranked(ServerLevel level, Network network, GridKey key) {
        for (NetworkTicker ticker : network.tickers()) {
            if (ticker != this && ticker instanceof ExportCableBlockEntity other && !other.isRemoved()
                    && other.settings.priority() > settings.priority() && other.accepts(level, network, key)) {
                return true;
            }
        }
        return false;
    }

    private boolean accepts(ServerLevel level, Network network, GridKey key) {
        if (!isActive(level) || network.isStorageTarget(targetPos()) || !settings.allows(key, false)) {
            return false;
        }
        if (key instanceof GridKey.ItemKey item) {
            return hasRoom(itemHandler(), item.resource());
        }
        if (key instanceof GridKey.FluidKey fluid) {
            return hasRoom(fluidHandler(), fluid.resource());
        }
        return false;
    }

    private static <R extends Resource> boolean hasRoom(@Nullable ResourceHandler<R> handler, R resource) {
        if (handler == null) {
            return false;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            return handler.insert(resource, 1, transaction) > 0;
        }
    }

    private List<GridKey> candidates(Network network, RandomSource random) {
        List<GridKey> candidates = new ArrayList<>();
        if (settings.filterMode() == FilterMode.ALLOW) {
            for (int i = 0; i < DeviceSettings.FILTER_SLOTS; i++) {
                GridKey key = settings.filter(i);
                if (key != null) {
                    candidates.add(key);
                }
            }
        } else {
            network.items().snapshot().keySet().forEach(resource -> candidates.add(new GridKey.ItemKey(resource)));
            network.fluids().snapshot().keySet().forEach(resource -> candidates.add(new GridKey.FluidKey(resource)));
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
}