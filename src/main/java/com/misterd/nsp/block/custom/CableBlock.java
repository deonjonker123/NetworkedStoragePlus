package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

public class CableBlock extends ConnectableBlock {
    public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);

    public CableBlock(Properties properties) {
        super(Block.box(6, 6, 6, 10, 10, 10), Block.box(6, 6, 0, 10, 10, 6), properties);
    }

    @Override
    protected MapCodec<CableBlock> codec() {
        return CODEC;
    }
}