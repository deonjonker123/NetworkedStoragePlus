package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.terminal.TerminalAction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record TerminalActionPayload(int containerId, TerminalAction action, Optional<GridKey> key) implements CustomPacketPayload {
    public static final Type<TerminalActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "terminal_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TerminalActionPayload::containerId,
            TerminalAction.STREAM_CODEC, TerminalActionPayload::action,
            ByteBufCodecs.optional(GridKey.STREAM_CODEC), TerminalActionPayload::key,
            TerminalActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}