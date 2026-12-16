
package com.ratelimiter;

import java.util.concurrent.atomic.AtomicLong;

public class Stats {

    private final AtomicLong totalAllowed = new AtomicLong(0);
    private final AtomicLong totalRejected = new AtomicLong(0);

    public void recordAllowed() {
        totalAllowed.incrementAndGet();
    }

    public void recordRejected() {
        totalRejected.incrementAndGet();
    }

    public long getTotalAllowed() {
        return totalAllowed.get();
    }

    public long getTotalRejected() {
        return totalRejected.get();
    }
}
