package com.misterd.nsp.terminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record GridEntry(GridKey key, long amount) {
    public static final StreamCodec<RegistryFriendlyByteBuf, GridEntry> STREAM_CODEC = StreamCodec.composite(
            GridKey.STREAM_CODEC, GridEntry::key,
            ByteBufCodecs.VAR_LONG, GridEntry::amount,
            GridEntry::new);
}