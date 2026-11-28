package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.storage.HandlerStorage;
import com.misterd.nsp.storage.StorageCollector;
import com.misterd.nsp.storage.StorageProvider;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ConnectorBlockEntity extends DeviceBlockEntity implements StorageProvider {
    public ConnectorBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.CONNECTOR_BE.get(), pos, state);
    }

    @Override
    public boolean hasPriority() {
        return true;
    }

    @Override
    public void provideStorages(StorageCollector collector) {
        if (!isActive()) {
            return;
        }
        boolean insert = settings.accessMode().canInsert();
        boolean extract = settings.accessMode().canExtract();
        if (settings.allowsItems()) {
            collector.addItemStorage(new HandlerStorage<>(this::itemHandler, resource -> settings.allows(new GridKey.ItemKey(resource), true), insert, extract), settings.priority());
        }
        if (settings.allowsFluids()) {
            collector.addFluidStorage(new HandlerStorage<>(this::fluidHandler, resource -> settings.allows(new GridKey.FluidKey(resource), true), insert, extract), settings.priority());
        }
    }
}