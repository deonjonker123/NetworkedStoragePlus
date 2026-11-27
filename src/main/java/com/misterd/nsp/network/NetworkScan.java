package com.misterd.nsp.network;

import com.misterd.nsp.block.custom.ControllerBlock;
import com.misterd.nsp.block.custom.NetworkNode;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public record NetworkScan(Set<BlockPos> nodes, int controllers, int[] counts, LongSet chunks, LongSet frontier, boolean truncated) {
    public static NetworkScan of(Level level, BlockPos start, BlockState startState, int limit) {
        Set<BlockPos> nodes = new HashSet<>();
        int[] counts = new int[NodeKind.values().length];
        LongSet chunks = new LongOpenHashSet();
        LongSet frontier = new LongOpenHashSet();
        Deque<BlockPos> queue = new ArrayDeque<>();
        int controllers = 0;
        BlockPos origin = start.immutable();
        nodes.add(origin);
        queue.add(origin);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            BlockState state = pos.equals(origin) ? startState : level.getBlockState(pos);
            chunks.add(ChunkPos.pack(pos));
            counts[NodeKind.of(state.getBlock()).ordinal()]++;
            if (state.getBlock() instanceof ControllerBlock) {
                controllers++;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (nodes.contains(next)) {
                    continue;
                }
                if (!level.isLoaded(next)) {
                    frontier.add(ChunkPos.pack(next));
                    continue;
                }
                if (!NetworkNode.linked(state, level.getBlockState(next), direction)) {
                    continue;
                }
                if (nodes.size() >= limit) {
                    return new NetworkScan(nodes, controllers, counts, chunks, frontier, true);
                }
                nodes.add(next);
                queue.add(next);
            }
        }
        return new NetworkScan(nodes, controllers, counts, chunks, frontier, false);
    }
}