package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record StockDetectorAmountPayload(int containerId, long amount) implements CustomPacketPayload {
    public static final Type<StockDetectorAmountPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "stock_detector_amount"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockDetectorAmountPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StockDetectorAmountPayload::containerId,
            ByteBufCodecs.VAR_LONG, StockDetectorAmountPayload::amount,
            StockDetectorAmountPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}