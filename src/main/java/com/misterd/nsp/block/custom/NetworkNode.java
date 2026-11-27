package com.misterd.nsp.block.custom;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface NetworkNode {
    default boolean connectsTo(BlockState state, Direction side) {
        return true;
    }
}