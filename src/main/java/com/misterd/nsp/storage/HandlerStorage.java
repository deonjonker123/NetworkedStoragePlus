package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class HandlerStorage<R extends Resource> implements NetworkStorage<R> {
    private final Supplier<@Nullable ResourceHandler<R>> handler;
    private final Predicate<R> filter;
    private final BooleanSupplier canInsert;
    private final BooleanSupplier canExtract;

    public HandlerStorage(Supplier<@Nullable ResourceHandler<R>> handler, Predicate<R> filter, BooleanSupplier canInsert, BooleanSupplier canExtract) {
        this.handler = handler;
        this.filter = filter;
        this.canInsert = canInsert;
        this.canExtract = canExtract;
    }

    @Override
    public long insert(R resource, long amount, boolean simulate) {
        ResourceHandler<R> target = handler.get();
        if (target == null || amount <= 0 || !canInsert.getAsBoolean() || !filter.test(resource)) {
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
        if (target == null || amount <= 0 || !canExtract.getAsBoolean() || !filter.test(resource)) {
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
        if (target == null || !canExtract.getAsBoolean() || !filter.test(resource)) {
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
    public void collect(Map<R, Long> into) {
        ResourceHandler<R> target = handler.get();
        if (target == null || !canExtract.getAsBoolean()) {
            return;
        }
        for (int i = 0; i < target.size(); i++) {
            R resource = target.getResource(i);
            long amount = target.getAmountAsLong(i);
            if (!resource.isEmpty() && amount > 0 && filter.test(resource)) {
                into.merge(resource, amount, Long::sum);
            }
        }
    }

    @Override
    public boolean holds(R resource) {
        ResourceHandler<R> target = handler.get();
        if (target == null) {
            return false;
        }
        for (int i = 0; i < target.size(); i++) {
            if (resource.equals(target.getResource(i)) && target.getAmountAsLong(i) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public long stored() {
        ResourceHandler<R> target = handler.get();
        if (target == null || !canExtract.getAsBoolean()) {
            return 0;
        }
        long total = 0;
        for (int i = 0; i < target.size(); i++) {
            R resource = target.getResource(i);
            if (!resource.isEmpty() && filter.test(resource)) {
                total += target.getAmountAsLong(i);
            }
        }
        return total;
    }

    @Override
    public boolean visible(R resource) {
        return handler.get() != null && canExtract.getAsBoolean() && filter.test(resource);
    }

    @Override
    public long capacity() {
        return 0;
    }
}