package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.resource.Resource;

import java.util.Map;

public interface NetworkStorage<R extends Resource> {
    long insert(R resource, long amount, boolean simulate);

    long extract(R resource, long amount, boolean simulate);

    long getAmount(R resource);

    void collect(Map<R, Long> into);

    boolean holds(R resource);

    boolean visible(R resource);

    long stored();

    long capacity();
}