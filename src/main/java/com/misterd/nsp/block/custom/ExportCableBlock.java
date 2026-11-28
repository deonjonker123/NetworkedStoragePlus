package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.ExportCableBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class ExportCableBlock extends DeviceCableBlock {
    public static final MapCodec<ExportCableBlock> CODEC = simpleCodec(ExportCableBlock::new);

    public ExportCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExportCableBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<ExportCableBlock> codec() {
        return CODEC;
    }
}