package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.component.DiskUsage;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.item.custom.DiskItem;
import com.misterd.nsp.network.NetworkManager;
import com.misterd.nsp.storage.DiskData;
import com.misterd.nsp.storage.DiskStorage;
import com.misterd.nsp.storage.StorageCollector;
import com.misterd.nsp.storage.StorageProvider;
import com.misterd.nsp.util.DiskType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class DriveBlockEntity extends BlockEntity implements StorageProvider {
    public static final int SLOTS = 10;
    public static final int MIN_PRIORITY = -999;
    public static final int MAX_PRIORITY = 999;
    private static final String DISKS_KEY = "disks";
    private static final String PRIORITY_KEY = "priority";
    private static final int USAGE_INTERVAL = 20;

    private final ItemStacksResourceHandler disks = createHandler(this::markDisksChanged);
    private final DiskStorage<?>[] storages = new DiskStorage<?>[SLOTS];
    private final List<DiskStorage<ItemResource>> itemDisks = new ArrayList<>();
    private final List<DiskStorage<FluidResource>> fluidDisks = new ArrayList<>();
    private final Set<UUID> claimed = new HashSet<>();
    private int priority;
    private boolean remount = true;
    private boolean refreshing;
    private int usageTimer;

    public DriveBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.DRIVE_BE.get(), pos, state);
    }

    public static ItemStacksResourceHandler createHandler(Runnable onChange) {
        return new ItemStacksResourceHandler(SLOTS) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                return resource.getItem() instanceof DiskItem;
            }

            @Override
            protected int getCapacity(int index, ItemResource resource) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int index, ItemStack previousContents) {
                onChange.run();
            }
        };
    }

    public static void serverTick(DriveBlockEntity drive) {
        if (drive.remount) {
            drive.remount();
        }
        if (++drive.usageTimer >= USAGE_INTERVAL) {
            drive.usageTimer = 0;
            drive.refreshUsage();
        }
    }

    public ItemStacksResourceHandler getDisks() {
        return disks;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int value) {
        int clamped = Mth.clamp(value, MIN_PRIORITY, MAX_PRIORITY);
        if (clamped == priority) {
            return;
        }
        priority = clamped;
        setChanged();
        if (level != null) {
            NetworkManager.nodeChanged(level, worldPosition);
        }
    }

    public int fillPermille(int slot) {
        DiskStorage<?> storage = storages[slot];
        if (storage == null || storage.capacity() <= 0) {
            return 0;
        }
        return (int) Math.min(1000, storage.stored() * 1000 / storage.capacity());
    }

    public long itemsStored() {
        long total = 0;
        for (DiskStorage<ItemResource> storage : itemDisks) {
            total += storage.stored();
        }
        return total;
    }

    public long itemsCapacity() {
        long total = 0;
        for (DiskStorage<ItemResource> storage : itemDisks) {
            total += storage.capacity();
        }
        return total;
    }

    public long fluidsStored() {
        long total = 0;
        for (DiskStorage<FluidResource> storage : fluidDisks) {
            total += storage.stored();
        }
        return total;
    }

    public long fluidsCapacity() {
        long total = 0;
        for (DiskStorage<FluidResource> storage : fluidDisks) {
            total += storage.capacity();
        }
        return total;
    }

    @Override
    public void provideStorages(StorageCollector collector) {
        for (DiskStorage<ItemResource> storage : itemDisks) {
            collector.addItemStorage(storage, priority);
        }
        for (DiskStorage<FluidResource> storage : fluidDisks) {
            collector.addFluidStorage(storage, priority);
        }
    }

    public void markDisksChanged() {
        setChanged();
        if (!refreshing) {
            remount = true;
        }
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void remount() {
        remount = false;
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        DiskData data = DiskData.get(serverLevel);
        release(data);
        itemDisks.clear();
        fluidDisks.clear();
        for (int slot = 0; slot < SLOTS; slot++) {
            storages[slot] = null;
            ItemResource resource = disks.getResource(slot);
            if (resource.isEmpty() || !(resource.getItem() instanceof DiskItem disk)) {
                continue;
            }
            ItemStack stack = resource.toStack(1);
            UUID id = stack.get(NSPDataComponents.DISK_ID.get());
            if (id == null) {
                id = UUID.randomUUID();
                stack.set(NSPDataComponents.DISK_ID.get(), id);
                replace(slot, stack);
            }
            if (claimed.contains(id) || !data.claim(id, this)) {
                continue;
            }
            claimed.add(id);
            if (disk.type() == DiskType.ITEM) {
                DiskStorage<ItemResource> storage = data.itemStorage(id, disk.capacity(), disk.typeLimit());
                itemDisks.add(storage);
                storages[slot] = storage;
            } else {
                DiskStorage<FluidResource> storage = data.fluidStorage(id, disk.capacity(), disk.typeLimit());
                fluidDisks.add(storage);
                storages[slot] = storage;
            }
        }
        NetworkManager.nodeChanged(serverLevel, worldPosition);
    }

    private void refreshUsage() {
        for (int slot = 0; slot < SLOTS; slot++) {
            DiskStorage<?> storage = storages[slot];
            if (storage == null) {
                continue;
            }
            ItemStack stack = disks.getResource(slot).toStack(1);
            DiskUsage usage = new DiskUsage(storage.stored(), storage.types());
            if (!usage.equals(stack.get(NSPDataComponents.DISK_USAGE.get()))) {
                stack.set(NSPDataComponents.DISK_USAGE.get(), usage);
                replace(slot, stack);
            }
        }
    }

    private void replace(int slot, ItemStack stack) {
        refreshing = true;
        disks.set(slot, ItemResource.of(stack), 1);
        refreshing = false;
    }

    private void release(DiskData data) {
        for (UUID id : claimed) {
            data.release(id, this);
        }
        claimed.clear();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel serverLevel) {
            release(DiskData.get(serverLevel));
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemResource resource = disks.getResource(slot);
            if (!resource.isEmpty()) {
                Block.popResource(level, pos, resource.toStack(1));
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        disks.serialize(output.child(DISKS_KEY));
        output.putInt(PRIORITY_KEY, priority);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ItemStacksResourceHandler loaded = createHandler(() -> {});
        loaded.deserialize(input.childOrEmpty(DISKS_KEY));
        for (int slot = 0; slot < Math.min(loaded.size(), SLOTS); slot++) {
            disks.set(slot, loaded.getResource(slot), (int) loaded.getAmountAsLong(slot));
        }
        priority = Mth.clamp(input.getIntOr(PRIORITY_KEY, 0), MIN_PRIORITY, MAX_PRIORITY);
        remount = true;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}