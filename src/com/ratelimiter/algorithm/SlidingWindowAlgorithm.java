package com.ratelimiter.algorithm;

import com.ratelimiter.RateLimitConfig;
import com.ratelimiter.RateLimitResult;

import java.util.ArrayDeque;
import java.util.Deque;

public class SlidingWindowAlgorithm implements RateLimitAlgorithm {

    private final int limit;
    private final long windowNanos;

    private final Deque<Long> requestTimestamps;

    public SlidingWindowAlgorithm(RateLimitConfig config) {

        if (config.getPolicy() != RateLimitConfig.Policy.SLIDING_WINDOW) {
            throw new IllegalArgumentException("Invalid policy");
        }

        this.limit = config.getLimit();
        this.windowNanos = config.getWindowMs() * 1_000_000L;
        this.requestTimestamps = new ArrayDeque<>();
    }

    @Override
    public synchronized RateLimitResult check() {

        long now = System.nanoTime();

        while (!requestTimestamps.isEmpty()
                && now - requestTimestamps.peekFirst() >= windowNanos) {

            requestTimestamps.pollFirst();
        }

        if (requestTimestamps.size() < limit) {

            requestTimestamps.addLast(now);

            int remaining = limit - requestTimestamps.size();

            long resetAfterMs = calculateResetTime(now);

            return new RateLimitResult(true, remaining, resetAfterMs);
        }

        long resetAfterMs = calculateResetTime(now);

        return new RateLimitResult(false, 0, resetAfterMs);
    }

    private long calculateResetTime(long now) {

        if (requestTimestamps.isEmpty()) {
            return 0;
        }

        long oldest = requestTimestamps.peekFirst();

        long remainingNanos = windowNanos - (now - oldest);

        return (remainingNanos + 999_999L) / 1_000_000L;
    }
}