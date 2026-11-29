package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public record StockDetectorKeyPayload(int containerId, Optional<GridKey> key) implements CustomPacketPayload {
    public static final Type<StockDetectorKeyPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "stock_detector_key"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockDetectorKeyPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StockDetectorKeyPayload::containerId,
            ByteBufCodecs.optional(GridKey.STREAM_CODEC), StockDetectorKeyPayload::key,
            StockDetectorKeyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}