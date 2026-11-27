package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;

public class ControllerBlock extends NetworkMachineBlock {
    public static final MapCodec<ControllerBlock> CODEC = simpleCodec(ControllerBlock::new);

    public ControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ControllerBlock> codec() {
        return CODEC;
    }
}