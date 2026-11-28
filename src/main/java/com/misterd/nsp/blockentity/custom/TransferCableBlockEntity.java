package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkTicker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TransferCableBlockEntity extends DeviceCableBlockEntity implements NetworkTicker {
    private int timer;

    protected TransferCableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int tickPriority() {
        return 0;
    }

    @Override
    public void tickOnNetwork(ServerLevel level, Network network) {
        if (!isActive(level) || ++timer < interval()) {
            return;
        }
        timer = 0;
        if (!network.isStorageTarget(targetPos())) {
            transfer(level, network);
        }
    }

    protected boolean isActive(ServerLevel level) {
        return true;
    }

    protected int interval() {
        return NSPConfig.deviceInterval();
    }

    protected long itemBudget() {
        return NSPConfig.itemsPerOperation();
    }

    protected long fluidBudget() {
        return NSPConfig.fluidPerOperation();
    }

    protected abstract void transfer(ServerLevel level, Network network);
}