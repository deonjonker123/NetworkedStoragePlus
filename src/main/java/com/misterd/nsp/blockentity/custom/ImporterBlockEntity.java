package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.device.DeviceTransfer;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ImporterBlockEntity extends TransferDeviceBlockEntity {
    public ImporterBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.IMPORTER_BE.get(), pos, state);
    }

    @Override
    public boolean hasPriority() {
        return false;
    }

    @Override
    protected void operate(ServerLevel level, Network network) {
        if (!ready() || network.isStorageTarget(targetPos())) {
            return;
        }
        ResourceHandler<ItemResource> items = itemHandler();
        if (settings.allowsItems() && items != null) {
            DeviceTransfer.pull(items, network.items(), resource -> settings.allows(new GridKey.ItemKey(resource), true), itemBudget());
        }
        ResourceHandler<FluidResource> fluids = fluidHandler();
        if (settings.allowsFluids() && fluids != null) {
            DeviceTransfer.pull(fluids, network.fluids(), resource -> settings.allows(new GridKey.FluidKey(resource), true), fluidBudget());
        }
    }
}