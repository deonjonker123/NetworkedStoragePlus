package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record OpenWirelessTerminalPayload(boolean crafting) implements CustomPacketPayload {
    public static final Type<OpenWirelessTerminalPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "open_wireless_terminal"));

    public static final StreamCodec<ByteBuf, OpenWirelessTerminalPayload> STREAM_CODEC = ByteBufCodecs.BOOL.map(OpenWirelessTerminalPayload::new, OpenWirelessTerminalPayload::crafting);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}