package com.ratelimiter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitConfigTest {

    @Test
    void shouldRejectNullPolicy() {
        assertThrows(IllegalArgumentException.class, () ->
                new RateLimitConfig(null, 3, 1000, 3, 1)
        );
    }

    @Test
    void shouldRejectInvalidSlidingWindowLimit() {
        assertThrows(IllegalArgumentException.class, () ->
                new RateLimitConfig(
                        RateLimitConfig.Policy.SLIDING_WINDOW,
                        0, 1000, 0, 0
                )
        );
    }

    @Test
    void shouldRejectInvalidSlidingWindowDuration() {
        assertThrows(IllegalArgumentException.class, () ->
                new RateLimitConfig(
                        RateLimitConfig.Policy.SLIDING_WINDOW,
                        3, 0, 0, 0
                )
        );
    }

    @Test
    void shouldRejectInvalidTokenBucketCapacity() {
        assertThrows(IllegalArgumentException.class, () ->
                new RateLimitConfig(
                        RateLimitConfig.Policy.TOKEN_BUCKET,
                        0, 0, 0, 1
                )
        );
    }

    @Test
    void shouldRejectNegativeRefillRate() {
        assertThrows(IllegalArgumentException.class, () ->
                new RateLimitConfig(
                        RateLimitConfig.Policy.TOKEN_BUCKET,
                        0, 0, 3, -1
                )
        );
    }
}