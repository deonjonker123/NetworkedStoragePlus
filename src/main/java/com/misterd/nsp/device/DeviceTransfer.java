package com.misterd.nsp.device;

import com.misterd.nsp.storage.StorageList;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public final class DeviceTransfer {
    private DeviceTransfer() {
    }

    public static <R extends Resource> long pull(ResourceHandler<R> handler, StorageList<R> storage, Predicate<R> filter, long budget) {
        long moved = 0;
        @Nullable Set<R> rejected = null;
        for (int i = 0; i < handler.size() && moved < budget; i++) {
            R resource = handler.getResource(i);
            if (resource.isEmpty() || (rejected != null && rejected.contains(resource)) || !filter.test(resource)) {
                continue;
            }
            int available;
            try (Transaction transaction = Transaction.openRoot()) {
                available = handler.extract(i, resource, (int) Math.min(budget - moved, Integer.MAX_VALUE), transaction);
            }
            if (available <= 0) {
                continue;
            }
            long room = storage.insert(resource, available, true);
            if (room <= 0) {
                if (rejected == null) {
                    rejected = new HashSet<>();
                }
                rejected.add(resource);
                continue;
            }
            int extracted;
            try (Transaction transaction = Transaction.openRoot()) {
                extracted = handler.extract(i, resource, (int) room, transaction);
                transaction.commit();
            }
            if (extracted <= 0) {
                continue;
            }
            long inserted = storage.insert(resource, extracted, false);
            if (inserted < extracted) {
                try (Transaction transaction = Transaction.openRoot()) {
                    handler.insert(resource, (int) (extracted - inserted), transaction);
                    transaction.commit();
                }
            }
            moved += inserted;
        }
        return moved;
    }

    public static <R extends Resource> long push(ResourceHandler<R> handler, StorageList<R> storage, R resource, long budget) {
        long available = storage.getAmount(resource);
        if (available <= 0 || budget <= 0) {
            return 0;
        }
        int accepted;
        try (Transaction transaction = Transaction.openRoot()) {
            accepted = handler.insert(resource, (int) Math.min(Math.min(available, budget), Integer.MAX_VALUE), transaction);
        }
        if (accepted <= 0) {
            return 0;
        }
        long taken = storage.extract(resource, accepted, false);
        if (taken <= 0) {
            return 0;
        }
        int inserted;
        try (Transaction transaction = Transaction.openRoot()) {
            inserted = handler.insert(resource, (int) taken, transaction);
            transaction.commit();
        }
        if (inserted < taken) {
            storage.insert(resource, taken - inserted, false);
        }
        return inserted;
    }
}