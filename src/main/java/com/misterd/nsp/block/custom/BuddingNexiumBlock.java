package com.misterd.nsp.block.custom;

import com.misterd.nsp.block.NSPBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public class BuddingNexiumBlock extends AmethystBlock {
    public static final MapCodec<BuddingNexiumBlock> CODEC = simpleCodec(BuddingNexiumBlock::new);
    private static final Direction[] DIRECTIONS = Direction.values();

    public BuddingNexiumBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<BuddingNexiumBlock> codec() {
        return CODEC;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0) {
            return;
        }
        Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos target = pos.relative(direction);
        BlockState current = level.getBlockState(target);
        Block next = nextStage(current, direction);
        if (next != null) {
            level.setBlockAndUpdate(target, next.defaultBlockState()
                    .setValue(AmethystClusterBlock.FACING, direction)
                    .setValue(AmethystClusterBlock.WATERLOGGED, current.getFluidState().getType() == Fluids.WATER));
        }
    }

    private static @Nullable Block nextStage(BlockState current, Direction direction) {
        if (BuddingAmethystBlock.canClusterGrowAtState(current)) {
            return NSPBlocks.SMALL_NEXIUM_BUD.get();
        }
        if (!(current.getBlock() instanceof AmethystClusterBlock) || current.getValue(AmethystClusterBlock.FACING) != direction) {
            return null;
        }
        if (current.is(NSPBlocks.SMALL_NEXIUM_BUD.get())) {
            return NSPBlocks.MEDIUM_NEXIUM_BUD.get();
        }
        if (current.is(NSPBlocks.MEDIUM_NEXIUM_BUD.get())) {
            return NSPBlocks.LARGE_NEXIUM_BUD.get();
        }
        if (current.is(NSPBlocks.LARGE_NEXIUM_BUD.get())) {
            return NSPBlocks.NEXIUM_CLUSTER.get();
        }
        return null;
    }
}