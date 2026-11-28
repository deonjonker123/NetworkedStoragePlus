package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

public class HandlerStorage<R extends Resource> implements NetworkStorage<R> {
    private final Supplier<@Nullable ResourceHandler<R>> handler;

    public HandlerStorage(Supplier<@Nullable ResourceHandler<R>> handler) {
        this.handler = handler;
    }

    @Override
    public long insert(R resource, long amount, boolean simulate) {
        ResourceHandler<R> target = handler.get();
        if (target == null || amount <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = target.insert(resource, (int) Math.min(amount, Integer.MAX_VALUE), transaction);
            if (!simulate) {
                transaction.commit();
            }
            return moved;
        }
    }

    @Override
    public long extract(R resource, long amount, boolean simulate) {
        ResourceHandler<R> target = handler.get();
        if (target == null || amount <= 0) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int moved = target.extract(resource, (int) Math.min(amount, Integer.MAX_VALUE), transaction);
            if (!simulate) {
                transaction.commit();
            }
            return moved;
        }
    }

    @Override
    public long getAmount(R resource) {
        ResourceHandler<R> target = handler.get();
        if (target == null) {
            return 0;
        }
        long total = 0;
        for (int i = 0; i < target.size(); i++) {
            if (resource.equals(target.getResource(i))) {
                total += target.getAmountAsLong(i);
            }
        }
        return total;
    }

    @Override
    public Set<R> resources() {
        Set<R> resources = new LinkedHashSet<>();
        ResourceHandler<R> target = handler.get();
        if (target == null) {
            return resources;
        }
        for (int i = 0; i < target.size(); i++) {
            R resource = target.getResource(i);
            if (!resource.isEmpty() && target.getAmountAsLong(i) > 0) {
                resources.add(resource);
            }
        }
        return resources;
    }

    @Override
    public long stored() {
        ResourceHandler<R> target = handler.get();
        if (target == null) {
            return 0;
        }
        long total = 0;
        for (int i = 0; i < target.size(); i++) {
            if (!target.getResource(i).isEmpty()) {
                total += target.getAmountAsLong(i);
            }
        }
        return total;
    }

    @Override
    public long capacity() {
        return 0;
    }
}