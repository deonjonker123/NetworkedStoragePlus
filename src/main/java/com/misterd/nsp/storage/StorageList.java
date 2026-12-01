package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.resource.Resource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StorageList<R extends Resource> {
    private final List<Entry<R>> entries = new ArrayList<>();

    public void add(NetworkStorage<R> storage, int priority) {
        entries.add(new Entry<>(storage, priority));
    }

    public void clear() {
        entries.clear();
    }

    public void sort() {
        entries.sort(Comparator.comparingInt((Entry<R> entry) -> entry.priority()).reversed());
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
            boolean[] offered = new boolean[end - start];
            for (int i = start; i < end && remaining > 0; i++) {
                NetworkStorage<R> storage = entries.get(i).storage();
                if (storage.holds(resource)) {
                    offered[i - start] = true;
                    remaining -= storage.insert(resource, remaining, simulate);
                }
            }
            for (int i = start; i < end && remaining > 0; i++) {
                if (!offered[i - start]) {
                    remaining -= entries.get(i).storage().insert(resource, remaining, simulate);
                }
            }
            start = end;
        }
        return amount - remaining;
    }

    public long extract(R resource, long amount, boolean simulate) {
        long remaining = amount;
        for (int i = entries.size() - 1; i >= 0 && remaining > 0; i--) {
            remaining -= entries.get(i).storage().extract(resource, remaining, simulate);
        }
        return amount - remaining;
    }

    public long getAmount(R resource) {
        long total = 0;
        for (Entry<R> entry : entries) {
            total += entry.storage().getAmount(resource);
        }
        return total;
    }

    public Map<R, Long> snapshot() {
        Map<R, Long> merged = new LinkedHashMap<>();
        for (Entry<R> entry : entries) {
            entry.storage().collect(merged);
        }
        return merged;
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