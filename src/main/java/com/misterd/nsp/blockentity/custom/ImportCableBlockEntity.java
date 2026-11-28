package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.device.DeviceTransfer;
import com.misterd.nsp.network.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ImportCableBlockEntity extends TransferCableBlockEntity {
    public ImportCableBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.IMPORT_CABLE_BE.get(), pos, state);
    }

    @Override
    protected void transfer(ServerLevel level, Network network) {
        ResourceHandler<ItemResource> items = itemHandler();
        if (items != null) {
            DeviceTransfer.pull(items, network.items(), resource -> true, itemBudget());
        }
        ResourceHandler<FluidResource> fluids = fluidHandler();
        if (fluids != null) {
            DeviceTransfer.pull(fluids, network.fluids(), resource -> true, fluidBudget());
        }
    }
}