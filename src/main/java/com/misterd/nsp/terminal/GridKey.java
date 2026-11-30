package com.misterd.nsp.terminal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Optional;
import java.util.stream.Stream;

public sealed interface GridKey permits GridKey.ItemKey, GridKey.FluidKey {
    StreamCodec<RegistryFriendlyByteBuf, GridKey> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public GridKey decode(RegistryFriendlyByteBuf buf) {
            return buf.readBoolean() ? new FluidKey(FluidResource.STREAM_CODEC.decode(buf)) : new ItemKey(ItemResource.STREAM_CODEC.decode(buf));
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, GridKey key) {
            if (key instanceof FluidKey fluid) {
                buf.writeBoolean(true);
                FluidResource.STREAM_CODEC.encode(buf, fluid.resource());
            } else if (key instanceof ItemKey item) {
                buf.writeBoolean(false);
                ItemResource.STREAM_CODEC.encode(buf, item.resource());
            }
        }
    };

    Codec<GridKey> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemResource.CODEC.optionalFieldOf("item").forGetter(key -> key instanceof ItemKey item ? Optional.of(item.resource()) : Optional.empty()),
            FluidResource.CODEC.optionalFieldOf("fluid").forGetter(key -> key instanceof FluidKey fluid ? Optional.of(fluid.resource()) : Optional.empty())
    ).apply(instance, (item, fluid) -> item.<GridKey>map(ItemKey::new).orElseGet(() -> new FluidKey(fluid.orElseThrow()))));

    String name();

    String mod();

    Stream<String> tags();

    boolean sameType(GridKey other);

    record ItemKey(ItemResource resource) implements GridKey {
        @Override
        public String name() {
            return resource.toStack().getHoverName().getString();
        }

        @Override
        public String mod() {
            return BuiltInRegistries.ITEM.getKey(resource.getItem()).getNamespace();
        }

        @Override
        public Stream<String> tags() {
            return resource.getItem().builtInRegistryHolder().tags().map(tag -> tag.location().toString());
        }

        @Override
        public boolean sameType(GridKey other) {
            return other instanceof ItemKey item && resource.getItem() == item.resource().getItem();
        }
    }

    record FluidKey(FluidResource resource) implements GridKey {
        @Override
        public String name() {
            return resource.toStack(1000).getHoverName().getString();
        }

        @Override
        public String mod() {
            return BuiltInRegistries.FLUID.getKey(resource.getFluid()).getNamespace();
        }

        @Override
        public Stream<String> tags() {
            return resource.getFluid().builtInRegistryHolder().tags().map(tag -> tag.location().toString());
        }

        @Override
        public boolean sameType(GridKey other) {
            return other instanceof FluidKey fluid && resource.getFluid() == fluid.resource().getFluid();
        }
    }
}