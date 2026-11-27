package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.resource.Resource;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

public class DiskStorage<R extends Resource> implements NetworkStorage<R> {
    private final Map<R, Long> contents;
    private final long capacity;
    private final int typeLimit;
    private final Runnable onChange;
    private long stored;

    public DiskStorage(Map<R, Long> contents, long capacity, int typeLimit, Runnable onChange) {
        this.contents = contents;
        this.capacity = capacity;
        this.typeLimit = typeLimit;
        this.onChange = onChange;
        for (long amount : contents.values()) {
            stored += amount;
        }
    }

    @Override
    public long insert(R resource, long amount, boolean simulate) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        if (!contents.containsKey(resource) && contents.size() >= typeLimit) {
            return 0;
        }
        long accepted = Math.min(amount, capacity - stored);
        if (accepted <= 0) {
            return 0;
        }
        if (!simulate) {
            contents.merge(resource, accepted, Long::sum);
            stored += accepted;
            onChange.run();
        }
        return accepted;
    }

    @Override
    public long extract(R resource, long amount, boolean simulate) {
        Long current = contents.get(resource);
        if (current == null || amount <= 0) {
            return 0;
        }
        long taken = Math.min(amount, current);
        if (!simulate) {
            if (taken == current) {
                contents.remove(resource);
            } else {
                contents.put(resource, current - taken);
            }
            stored -= taken;
            onChange.run();
        }
        return taken;
    }

    @Override
    public long getAmount(R resource) {
        return contents.getOrDefault(resource, 0L);
    }

    @Override
    public Set<R> resources() {
        return Collections.unmodifiableSet(contents.keySet());
    }

    @Override
    public long stored() {
        return stored;
    }

    @Override
    public long capacity() {
        return capacity;
    }

    public int types() {
        return contents.size();
    }
}