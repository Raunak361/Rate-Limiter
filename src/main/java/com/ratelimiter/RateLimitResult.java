package com.ratelimiter;

public record RateLimitResult(
        boolean allowed,
        int remaining,
        long resetAfterMs
) {}
