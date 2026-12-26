package com.educationcrm_global.cache;

import java.util.concurrent.ThreadLocalRandom;

/** Fresh TTL is randomized independently for every successful fill. */
public enum CacheRegion {
    CATALOG(180, 30, 300),
    SALES_REPORTS(60, 15, 120);

    private final long freshSeconds;
    private final long jitterSeconds;
    private final long staleSeconds;

    CacheRegion(long freshSeconds, long jitterSeconds, long staleSeconds) {
        this.freshSeconds = freshSeconds;
        this.jitterSeconds = jitterSeconds;
        this.staleSeconds = staleSeconds;
    }

    public long randomizedFreshSeconds() {
        return freshSeconds + ThreadLocalRandom.current()
                .nextLong(-jitterSeconds, jitterSeconds + 1);
    }

    public long staleSeconds() { return staleSeconds; }
}
