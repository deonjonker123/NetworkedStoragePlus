package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.ConnectorBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ConnectorBlock extends NetworkDeviceBlock {
    public static final MapCodec<ConnectorBlock> CODEC = simpleCodec(ConnectorBlock::new);
    private static final VoxelShape BODY = Shapes.or(
            Block.box(2, 2, 0, 14, 14, 2),
            Block.box(4, 4, 2, 12, 12, 5),
            Block.box(5, 5, 5, 11, 11, 11));

    public ConnectorBlock(Properties properties) {
        super(BODY, properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConnectorBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<ConnectorBlock> codec() {
        return CODEC;
    }
}