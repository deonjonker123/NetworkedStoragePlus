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

public class FilteredImportCableBlockEntity extends ConfigurableCableBlockEntity {
    public FilteredImportCableBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.FILTERED_IMPORT_CABLE_BE.get(), pos, state);
    }

    @Override
    protected void transfer(ServerLevel level, Network network) {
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