package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.ImporterBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ImporterBlock extends NetworkDeviceBlock {
    public static final MapCodec<ImporterBlock> CODEC = simpleCodec(ImporterBlock::new);
    private static final VoxelShape BODY = Shapes.or(
            Block.box(1, 1, 0, 15, 15, 2),
            Block.box(3, 3, 2, 13, 13, 4),
            Block.box(4, 4, 4, 12, 12, 5),
            Block.box(5, 5, 5, 11, 11, 11));

    public ImporterBlock(Properties properties) {
        super(BODY, properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ImporterBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<ImporterBlock> codec() {
        return CODEC;
    }
}