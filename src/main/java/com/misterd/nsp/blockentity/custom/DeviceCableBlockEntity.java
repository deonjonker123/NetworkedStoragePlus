package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.block.custom.DeviceCableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public abstract class DeviceCableBlockEntity extends BlockEntity {
    private @Nullable BlockCapabilityCache<ResourceHandler<ItemResource>, Direction> itemCache;
    private @Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, Direction> fluidCache;

    protected DeviceCableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(DeviceCableBlock.FACING);
    }

    public BlockPos targetPos() {
        return worldPosition.relative(facing());
    }

    protected @Nullable ResourceHandler<ItemResource> itemHandler() {
        return itemCache == null ? null : itemCache.getCapability();
    }

    protected @Nullable ResourceHandler<FluidResource> fluidHandler() {
        return fluidCache == null ? null : fluidCache.getCapability();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            Direction side = facing().getOpposite();
            itemCache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, serverLevel, targetPos(), side);
            fluidCache = BlockCapabilityCache.create(Capabilities.Fluid.BLOCK, serverLevel, targetPos(), side);
        }
    }
}