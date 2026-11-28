package com.misterd.nsp.device;

import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.util.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeviceSettings {
    public static final int FILTER_SLOTS = 9;
    public static final int MIN_PRIORITY = -999;
    public static final int MAX_PRIORITY = 999;
    private static final String FILTER_KEY = "filter";
    private static final String FILTER_MODE_KEY = "filter_mode";
    private static final String RESOURCE_MODE_KEY = "resource_mode";
    private static final String REDSTONE_MODE_KEY = "redstone_mode";
    private static final String PRIORITY_KEY = "priority";
    private static final Codec<List<FilterSlot>> FILTER_CODEC = FilterSlot.CODEC.listOf();
    private static final String ACCESS_MODE_KEY = "access_mode";
    private static final String EXPORT_MODE_KEY = "export_mode";

    private final GridKey[] filter = new GridKey[FILTER_SLOTS];
    private FilterMode filterMode = FilterMode.ALLOW;
    private ResourceMode resourceMode = ResourceMode.BOTH;
    private RedstoneMode redstoneMode = RedstoneMode.IGNORED;
    private int priority;
    private AccessMode accessMode = AccessMode.BOTH;

    public @Nullable GridKey filter(int slot) {
        return filter[slot];
    }

    public void setFilter(int slot, @Nullable GridKey key) {
        if (slot < 0 || slot >= FILTER_SLOTS) {
            return;
        }
        if (key != null) {
            for (int i = 0; i < FILTER_SLOTS; i++) {
                if (i != slot && key.equals(filter[i])) {
                    return;
                }
            }
        }
        filter[slot] = key;
    }

    public boolean isFilterEmpty() {
        for (GridKey key : filter) {
            if (key != null) {
                return false;
            }
        }
        return true;
    }

    public boolean isListed(GridKey key) {
        for (GridKey entry : filter) {
            if (key.equals(entry)) {
                return true;
            }
        }
        return false;
    }

    public FilterMode filterMode() {
        return filterMode;
    }

    public ResourceMode resourceMode() {
        return resourceMode;
    }

    public RedstoneMode redstoneMode() {
        return redstoneMode;
    }

    public void cycleFilterMode() {
        filterMode = filterMode.next();
    }

    public void cycleResourceMode() {
        resourceMode = resourceMode.next();
    }

    public void cycleRedstoneMode() {
        redstoneMode = redstoneMode.next();
    }

    public boolean allowsItems() {
        return resourceMode != ResourceMode.FLUIDS;
    }

    public boolean allowsFluids() {
        return resourceMode != ResourceMode.ITEMS;
    }

    public AccessMode accessMode() {
        return accessMode;
    }

    private ExportMode exportMode = ExportMode.FILL_FIRST;

    public boolean allows(GridKey key, boolean emptyAllows) {
        boolean item = key instanceof GridKey.ItemKey;
        if (item ? !allowsItems() : !allowsFluids()) {
            return false;
        }
        boolean listed = isListed(key);
        if (filterMode == FilterMode.ALLOW) {
            return listed || (emptyAllows && isFilterEmpty());
        }
        return !listed;
    }

    public int priority() {
        return priority;
    }

    public void setPriority(int value) {
        priority = Mth.clamp(value, MIN_PRIORITY, MAX_PRIORITY);
    }

    public void save(ValueOutput output) {
        List<FilterSlot> slots = new ArrayList<>();
        for (int i = 0; i < FILTER_SLOTS; i++) {
            if (filter[i] != null) {
                slots.add(new FilterSlot(i, filter[i]));
            }
        }
        output.store(FILTER_KEY, FILTER_CODEC, slots);
        output.putInt(FILTER_MODE_KEY, filterMode.ordinal());
        output.putInt(RESOURCE_MODE_KEY, resourceMode.ordinal());
        output.putInt(REDSTONE_MODE_KEY, redstoneMode.ordinal());
        output.putInt(PRIORITY_KEY, priority);
        output.putInt(ACCESS_MODE_KEY, accessMode.ordinal());
        output.putInt(EXPORT_MODE_KEY, exportMode.ordinal());
    }

    public void load(ValueInput input) {
        Arrays.fill(filter, null);
        input.read(FILTER_KEY, FILTER_CODEC).ifPresent(slots -> {
            for (FilterSlot slot : slots) {
                if (slot.slot() >= 0 && slot.slot() < FILTER_SLOTS) {
                    filter[slot.slot()] = slot.key();
                }
            }
        });
        filterMode = byOrdinal(FilterMode.values(), input.getIntOr(FILTER_MODE_KEY, 0));
        resourceMode = byOrdinal(ResourceMode.values(), input.getIntOr(RESOURCE_MODE_KEY, 0));
        redstoneMode = byOrdinal(RedstoneMode.values(), input.getIntOr(REDSTONE_MODE_KEY, 0));
        setPriority(input.getIntOr(PRIORITY_KEY, 0));
        accessMode = byOrdinal(AccessMode.values(), input.getIntOr(ACCESS_MODE_KEY, 0));
        exportMode = byOrdinal(ExportMode.values(), input.getIntOr(EXPORT_MODE_KEY, 0));
    }

    private static <E> E byOrdinal(E[] values, int ordinal) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : values[0];
    }

    private record FilterSlot(int slot, GridKey key) {
        private static final Codec<FilterSlot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("slot").forGetter(FilterSlot::slot),
                GridKey.CODEC.fieldOf("key").forGetter(FilterSlot::key)
        ).apply(instance, FilterSlot::new));
    }

    public void cycleAccessMode() {
        accessMode = accessMode.next();
    }

    public ExportMode exportMode() {
        return exportMode;
    }

    public void cycleExportMode() {
        exportMode = exportMode.next();
    }
}