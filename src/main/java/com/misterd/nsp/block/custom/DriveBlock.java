package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;

public class DriveBlock extends NetworkMachineBlock {
    public static final MapCodec<DriveBlock> CODEC = simpleCodec(DriveBlock::new);

    public DriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<DriveBlock> codec() {
        return CODEC;
    }
}