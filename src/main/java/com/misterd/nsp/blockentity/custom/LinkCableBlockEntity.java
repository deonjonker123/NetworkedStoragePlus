package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.storage.HandlerStorage;
import com.misterd.nsp.storage.StorageCollector;
import com.misterd.nsp.storage.StorageProvider;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class LinkCableBlockEntity extends DeviceCableBlockEntity implements StorageProvider {
    public LinkCableBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.LINK_CABLE_BE.get(), pos, state);
    }

    @Override
    public boolean hasGui() {
        return true;
    }

    @Override
    public boolean hasPriority() {
        return true;
    }

    private boolean canInsert() {
        return level != null && isActive(level) && settings.accessMode().canInsert();
    }

    private boolean canExtract() {
        return level != null && isActive(level) && settings.accessMode().canExtract();
    }

    @Override
    public void provideStorages(StorageCollector collector) {
        if (settings.allowsItems()) {
            collector.addItemStorage(new HandlerStorage<>(this::itemHandler, resource -> settings.allows(new GridKey.ItemKey(resource), true), this::canInsert, this::canExtract), settings.priority());
        }
        if (settings.allowsFluids()) {
            collector.addFluidStorage(new HandlerStorage<>(this::fluidHandler, resource -> settings.allows(new GridKey.FluidKey(resource), true), this::canInsert, this::canExtract), settings.priority());
        }
    }
}