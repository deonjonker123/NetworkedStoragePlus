package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;

public class TerminalBlock extends NetworkMachineBlock {
    public static final MapCodec<TerminalBlock> CODEC = simpleCodec(TerminalBlock::new);

    public TerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TerminalBlock> codec() {
        return CODEC;
    }
}