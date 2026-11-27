package com.misterd.nsp.terminal;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public enum TerminalAction {
    TAKE_STACK,
    TAKE_HALF,
    TAKE_TO_INVENTORY,
    INSERT_ALL,
    INSERT_ONE,
    FILL_CONTAINER,
    EMPTY_CONTAINER;

    public static final StreamCodec<ByteBuf, TerminalAction> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], TerminalAction::ordinal);
}