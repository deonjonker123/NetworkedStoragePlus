package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ExporterBlock extends NetworkDeviceBlock {
    public static final MapCodec<ExporterBlock> CODEC = simpleCodec(ExporterBlock::new);
    private static final VoxelShape BODY = Shapes.or(
            Block.box(5, 5, 0, 11, 11, 3),
            Block.box(3, 3, 3, 13, 13, 5),
            Block.box(5, 5, 5, 11, 11, 11));

    public ExporterBlock(Properties properties) {
        super(BODY, properties);
    }

    @Override
    protected MapCodec<ExporterBlock> codec() {
        return CODEC;
    }
}