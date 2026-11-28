package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.LinkCableBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class LinkCableBlock extends DeviceCableBlock {
    public static final MapCodec<LinkCableBlock> CODEC = simpleCodec(LinkCableBlock::new);

    public LinkCableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LinkCableBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<LinkCableBlock> codec() {
        return CODEC;
    }
}