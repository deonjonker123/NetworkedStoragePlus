package com.misterd.nsp.storage;

import com.misterd.nsp.NetworkedStoragePlus;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DiskData extends SavedData {
    private static final Codec<Map<UUID, Map<ItemResource, Long>>> ITEMS_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, contentsCodec(ItemResource.CODEC));
    private static final Codec<Map<UUID, Map<FluidResource, Long>>> FLUIDS_CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, contentsCodec(FluidResource.CODEC));

    public static final Codec<DiskData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ITEMS_CODEC.optionalFieldOf("items", Map.of()).forGetter(data -> data.items),
            FLUIDS_CODEC.optionalFieldOf("fluids", Map.of()).forGetter(data -> data.fluids)
    ).apply(instance, DiskData::new));

    public static final SavedDataType<DiskData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "disks"), DiskData::new, CODEC, null);

    private final Map<UUID, Map<ItemResource, Long>> items;
    private final Map<UUID, Map<FluidResource, Long>> fluids;
    private final Map<UUID, Object> owners = new HashMap<>();

    public DiskData() {
        this(Map.of(), Map.of());
    }

    private DiskData(Map<UUID, Map<ItemResource, Long>> items, Map<UUID, Map<FluidResource, Long>> fluids) {
        this.items = new HashMap<>(items);
        this.fluids = new HashMap<>(fluids);
    }

    public static DiskData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static <R> Codec<Map<R, Long>> contentsCodec(Codec<R> resourceCodec) {
        Codec<Map.Entry<R, Long>> entry = RecordCodecBuilder.create(instance -> instance.group(
                resourceCodec.fieldOf("resource").forGetter(Map.Entry::getKey),
                Codec.LONG.fieldOf("amount").forGetter(Map.Entry::getValue)
        ).apply(instance, Map::entry));
        return entry.listOf().xmap(list -> {
            Map<R, Long> map = new LinkedHashMap<>();
            for (Map.Entry<R, Long> e : list) {
                map.put(e.getKey(), e.getValue());
            }
            return map;
        }, map -> List.copyOf(map.entrySet()));
    }

    public DiskStorage<ItemResource> itemStorage(UUID id, long capacity, int typeLimit) {
        return new DiskStorage<>(items.computeIfAbsent(id, key -> new LinkedHashMap<>()), capacity, typeLimit, this::setDirty);
    }

    public DiskStorage<FluidResource> fluidStorage(UUID id, long capacity, int typeLimit) {
        return new DiskStorage<>(fluids.computeIfAbsent(id, key -> new LinkedHashMap<>()), capacity, typeLimit, this::setDirty);
    }

    public boolean isEmpty(UUID id) {
        Map<ItemResource, Long> itemContents = items.get(id);
        Map<FluidResource, Long> fluidContents = fluids.get(id);
        return (itemContents == null || itemContents.isEmpty()) && (fluidContents == null || fluidContents.isEmpty());
    }

    public void remove(UUID id) {
        if (items.remove(id) != null | fluids.remove(id) != null) {
            setDirty();
        }
    }

    public boolean claim(UUID id, Object owner) {
        Object current = owners.putIfAbsent(id, owner);
        return current == null || current == owner;
    }

    public void release(UUID id, Object owner) {
        owners.remove(id, owner);
    }
}