package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.terminal.GridEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record TerminalUpdatePayload(int containerId, boolean full, List<GridEntry> entries) implements CustomPacketPayload {
    public static final Type<TerminalUpdatePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "terminal_update"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalUpdatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TerminalUpdatePayload::containerId,
            ByteBufCodecs.BOOL, TerminalUpdatePayload::full,
            GridEntry.STREAM_CODEC.apply(ByteBufCodecs.list()), TerminalUpdatePayload::entries,
            TerminalUpdatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}