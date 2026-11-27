package com.misterd.nsp.block.custom;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public interface NetworkNode {
    default boolean connectsTo(BlockState state, Direction side) {
        return true;
    }

    static boolean linked(BlockState from, BlockState to, Direction direction) {
        return from.getBlock() instanceof NetworkNode source && source.connectsTo(from, direction)
                && to.getBlock() instanceof NetworkNode target && target.connectsTo(to, direction.getOpposite());
    }
}