package com.misterd.nsp.terminal;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

import java.util.function.IntFunction;

public enum TerminalAction {
    TAKE_STACK,
    TAKE_HALF,
    TAKE_TO_INVENTORY,
    INSERT_ALL,
    INSERT_ONE,
    FILL_CONTAINER,
    EMPTY_CONTAINER;

    private static final IntFunction<TerminalAction> BY_ID = ByIdMap.continuous(TerminalAction::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, TerminalAction> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, TerminalAction::ordinal);
}