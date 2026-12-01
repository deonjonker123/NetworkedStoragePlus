package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.LinkCableBlockEntity;
import com.misterd.nsp.network.NetworkManager;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

public class LinkCableBlock extends DeviceCableBlock {
    public static final MapCodec<LinkCableBlock> CODEC = simpleCodec(LinkCableBlock::new);

    public LinkCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LinkCableBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<LinkCableBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == state.getValue(FACING) && neighborState.hasProperty(BlockStateProperties.CHEST_TYPE) && level instanceof ServerLevel serverLevel) {
            NetworkManager.nodeChanged(serverLevel, pos);
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
}