package com.placement.dsa.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class TtlCacheTest {

    @Test
    @DisplayName("TtlCache caches loader output within TTL, respects invalidate(), and bypasses when TTL <= 0")
    void ttlCacheCachesAndInvalidatesCleanly() {
        AtomicInteger calls = new AtomicInteger(0);
        TtlCache<String> cache = new TtlCache<>(30_000L);

        assertThat(cache.getOrLoad(() -> "val-" + calls.incrementAndGet())).isEqualTo("val-1");
        assertThat(cache.getOrLoad(() -> "val-" + calls.incrementAndGet())).isEqualTo("val-1");
        assertThat(cache.getOrLoad(() -> "val-" + calls.incrementAndGet())).isEqualTo("val-1");
        assertThat(calls.get()).isEqualTo(1);

        cache.invalidate();
        assertThat(cache.getOrLoad(() -> "val-" + calls.incrementAndGet())).isEqualTo("val-2");
        assertThat(calls.get()).isEqualTo(2);

        TtlCache<String> disabledCache = new TtlCache<>(0L);
        assertThat(disabledCache.getOrLoad(() -> "d-" + calls.incrementAndGet())).isEqualTo("d-3");
        assertThat(disabledCache.getOrLoad(() -> "d-" + calls.incrementAndGet())).isEqualTo("d-4");
        assertThat(calls.get()).isEqualTo(4);
    }
}
