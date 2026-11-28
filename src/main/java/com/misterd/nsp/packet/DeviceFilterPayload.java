package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record DeviceFilterPayload(int containerId, int slot, Optional<GridKey> key) implements CustomPacketPayload {
    public static final Type<DeviceFilterPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "device_filter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DeviceFilterPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DeviceFilterPayload::containerId,
            ByteBufCodecs.VAR_INT, DeviceFilterPayload::slot,
            ByteBufCodecs.optional(GridKey.STREAM_CODEC), DeviceFilterPayload::key,
            DeviceFilterPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}