package com.placement.dsa.service.impl;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Lightweight, rollback-aware in-memory TTL cache for read-mostly data.
 * Automatically bypasses caching when TTL <= 0 or when an outer caller transaction
 * is active (preserving read-your-own-writes in @Transactional tests), and clears
 * cached state if an enclosing write transaction rolls back.
 */
final class TtlCache<T> {

    private record Entry<T>(T value, long expiresAtMillis) {}

    private final LongSupplier ttlMillisSupplier;
    private volatile Entry<T> cached;

    TtlCache(long defaultTtlMillis) {
        this(() -> defaultTtlMillis);
    }

    TtlCache(LongSupplier ttlMillisSupplier) {
        this.ttlMillisSupplier = ttlMillisSupplier;
    }

    T getOrLoad(Supplier<T> loader) {
        long ttl = ttlMillisSupplier.getAsLong();
        if (ttl <= 0L || TransactionSynchronizationManager.isActualTransactionActive()) {
            return loader.get();
        }
        long now = System.currentTimeMillis();
        Entry<T> current = this.cached;
        if (current != null && now < current.expiresAtMillis()) {
            return current.value();
        }
        T fresh = loader.get();
        if (fresh != null) {
            this.cached = new Entry<>(fresh, System.currentTimeMillis() + ttl);
        }
        return fresh;
    }

    void invalidate() {
        this.cached = null;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK || Objects.equals(status, STATUS_UNKNOWN)) {
                        cached = null;
                    }
                }
            });
        }
    }
}
