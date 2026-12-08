package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public record CraftingTransferPayload(int containerId, ResourceKey<Recipe<?>> recipe, List<List<ItemStack>> inputs, boolean max) implements CustomPacketPayload {
    public static final Type<CraftingTransferPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "crafting_transfer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CraftingTransferPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CraftingTransferPayload::containerId,
            ResourceKey.streamCodec(Registries.RECIPE), CraftingTransferPayload::recipe,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(1024)).apply(ByteBufCodecs.list(9)), CraftingTransferPayload::inputs,
            ByteBufCodecs.BOOL, CraftingTransferPayload::max,
            CraftingTransferPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}