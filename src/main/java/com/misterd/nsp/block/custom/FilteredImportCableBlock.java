package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.FilteredImportCableBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class FilteredImportCableBlock extends DeviceCableBlock {
    public static final MapCodec<FilteredImportCableBlock> CODEC = simpleCodec(FilteredImportCableBlock::new);

    public FilteredImportCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FilteredImportCableBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<FilteredImportCableBlock> codec() {
        return CODEC;
    }
}