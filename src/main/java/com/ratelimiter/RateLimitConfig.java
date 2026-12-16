package com.ratelimiter;

public class RateLimitConfig {

    public enum Policy {
        SLIDING_WINDOW,
        TOKEN_BUCKET
    }

    private final Policy policy;
    private final int limit;
    private final long windowMs;
    private final int capacity;
    private final double refillRate;

    public RateLimitConfig(Policy policy, int limit, long windowMs,
                           int capacity, double refillRate) {
        this.policy = policy;
        this.limit = limit;
        this.windowMs = windowMs;
        this.capacity = capacity;
        this.refillRate = refillRate;

        validate();
    }

    private void validate() {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }

        if (policy == Policy.SLIDING_WINDOW) {
            if (limit < 1 || windowMs < 1) {
                throw new IllegalArgumentException("Invalid sliding window configuration");
            }
        }

        if (policy == Policy.TOKEN_BUCKET) {
            if (capacity < 1 || refillRate < 0) {
                throw new IllegalArgumentException("Invalid token bucket configuration");
            }
        }
    }

    public Policy getPolicy() {
        return policy;
    }

    public int getLimit() {
        return limit;
    }

    public long getWindowMs() {
        return windowMs;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getRefillRate() {
        return refillRate;
    }
}
