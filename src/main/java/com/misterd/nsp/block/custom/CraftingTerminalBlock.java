package com.misterd.nsp.block.custom;

import com.mojang.serialization.MapCodec;

public class CraftingTerminalBlock extends NetworkMachineBlock {
    public static final MapCodec<CraftingTerminalBlock> CODEC = simpleCodec(CraftingTerminalBlock::new);

    public CraftingTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CraftingTerminalBlock> codec() {
        return CODEC;
    }
}