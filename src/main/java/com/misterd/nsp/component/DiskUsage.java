package com.misterd.nsp.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record DiskUsage(long stored, int types) {
    public static final DiskUsage EMPTY = new DiskUsage(0, 0);

    public static final Codec<DiskUsage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("stored").forGetter(DiskUsage::stored),
            Codec.INT.fieldOf("types").forGetter(DiskUsage::types)
    ).apply(instance, DiskUsage::new));

    public static final StreamCodec<ByteBuf, DiskUsage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, DiskUsage::stored,
            ByteBufCodecs.VAR_INT, DiskUsage::types,
            DiskUsage::new);
}