package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.storage.HandlerStorage;
import com.misterd.nsp.storage.StorageCollector;
import com.misterd.nsp.storage.StorageProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class LinkCableBlockEntity extends DeviceCableBlockEntity implements StorageProvider {
    public LinkCableBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.LINK_CABLE_BE.get(), pos, state);
    }

    @Override
    public void provideStorages(StorageCollector collector) {
        collector.addItemStorage(new HandlerStorage<>(this::itemHandler), 0);
        collector.addFluidStorage(new HandlerStorage<>(this::fluidHandler), 0);
    }
}