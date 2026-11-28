package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.ImportCableBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class ImportCableBlock extends DeviceCableBlock {
    public static final MapCodec<ImportCableBlock> CODEC = simpleCodec(ImportCableBlock::new);

    public ImportCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImportCableBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<ImportCableBlock> codec() {
        return CODEC;
    }
}