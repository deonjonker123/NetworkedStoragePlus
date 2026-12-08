package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.resource.Resource;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StorageList<R extends Resource> {
    private static final int CACHE_TICKS = 10;
    private final List<Entry<R>> entries = new ArrayList<>();
    private @Nullable Map<R, Long> cache;
    private int cacheAge;

    public void add(NetworkStorage<R> storage, int priority) {
        entries.add(new Entry<>(storage, priority));
        invalidate();
    }

    public void clear() {
        entries.clear();
        invalidate();
    }

    public void sort() {
        entries.sort(Comparator.comparingInt((Entry<R> entry) -> entry.priority()).reversed());
    }

    public void tick() {
        if (cache != null && ++cacheAge >= CACHE_TICKS) {
            invalidate();
        }
    }

    public void invalidate() {
        cache = null;
        cacheAge = 0;
    }

    public long insert(R resource, long amount, boolean simulate) {
        long remaining = amount;
        int start = 0;
        while (start < entries.size() && remaining > 0) {
            int end = start;
            int priority = entries.get(start).priority();
            while (end < entries.size() && entries.get(end).priority() == priority) {
                end++;
            }
            if (end - start == 1) {
                remaining -= insertInto(entries.get(start).storage(), resource, remaining, simulate);
            } else {
                boolean[] offered = new boolean[end - start];
                for (int i = start; i < end && remaining > 0; i++) {
                    NetworkStorage<R> storage = entries.get(i).storage();
                    if (storage.holds(resource)) {
                        offered[i - start] = true;
                        remaining -= insertInto(storage, resource, remaining, simulate);
                    }
                }
                for (int i = start; i < end && remaining > 0; i++) {
                    if (!offered[i - start]) {
                        remaining -= insertInto(entries.get(i).storage(), resource, remaining, simulate);
                    }
                }
            }
            start = end;
        }
        return amount - remaining;
    }

    private long insertInto(NetworkStorage<R> storage, R resource, long amount, boolean simulate) {
        long moved = storage.insert(resource, amount, simulate);
        if (!simulate && moved > 0 && cache != null && storage.visible(resource)) {
            adjust(cache, resource, moved);
        }
        return moved;
    }

    public long extract(R resource, long amount, boolean simulate) {
        long remaining = amount;
        for (int i = entries.size() - 1; i >= 0 && remaining > 0; i--) {
            long moved = entries.get(i).storage().extract(resource, remaining, simulate);
            remaining -= moved;
            if (!simulate && moved > 0 && cache != null) {
                adjust(cache, resource, -moved);
            }
        }
        return amount - remaining;
    }

    private static <R extends Resource> void adjust(Map<R, Long> map, R resource, long delta) {
        map.compute(resource, (key, value) -> {
            long next = (value == null ? 0 : value) + delta;
            return next > 0 ? next : null;
        });
    }

    public long getAmount(R resource) {
        return contents().getOrDefault(resource, 0L);
    }

    public Map<R, Long> snapshot() {
        return Collections.unmodifiableMap(contents());
    }

    private Map<R, Long> contents() {
        Map<R, Long> current = cache;
        if (current == null) {
            current = new LinkedHashMap<>();
            for (Entry<R> entry : entries) {
                entry.storage().collect(current);
            }
            cache = current;
            cacheAge = 0;
        }
        return current;
    }

    public long stored() {
        long total = 0;
        for (Entry<R> entry : entries) {
            total += entry.storage().stored();
        }
        return total;
    }

    public long capacity() {
        long total = 0;
        for (Entry<R> entry : entries) {
            total += entry.storage().capacity();
        }
        return total;
    }

    private record Entry<R extends Resource>(NetworkStorage<R> storage, int priority) {
    }
}