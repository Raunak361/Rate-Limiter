
package com.ratelimiter.algorithm;

import com.ratelimiter.RateLimitConfig;
import com.ratelimiter.RateLimitResult;

public class TokenBucketAlgorithm implements RateLimitAlgorithm {

    private final int capacity;
    private final double refillRate;

    private double tokens;
    private long lastRefillTimeNanos;

    public TokenBucketAlgorithm(RateLimitConfig config) {

        if (config.getPolicy() != RateLimitConfig.Policy.TOKEN_BUCKET) {
            throw new IllegalArgumentException("Invalid policy");
        }

        this.capacity = config.getCapacity();
        this.refillRate = config.getRefillRate();

        this.tokens = capacity;
        this.lastRefillTimeNanos = System.nanoTime();
    }

    @Override
    public synchronized RateLimitResult check() {

        long now = System.nanoTime();

        refillTokens(now);

        if (tokens >= 1) {

            tokens--;

            int remaining = (int) Math.floor(tokens);

            return new RateLimitResult(true, remaining, 0);
        }

        long resetAfterMs = 0;

        if (refillRate > 0) {
            double secondsNeeded = (1.0 - tokens) / refillRate;
            resetAfterMs = (long) (secondsNeeded * 1000);
        }

        return new RateLimitResult(false, 0, resetAfterMs);
    }

    private void refillTokens(long now) {

        long elapsedNanos = now - lastRefillTimeNanos;

        double elapsedSeconds = elapsedNanos / 1_000_000_000.0;

        double newTokens = elapsedSeconds * refillRate;

        tokens = Math.min(capacity, tokens + newTokens);

        lastRefillTimeNanos = now;
    }
}
