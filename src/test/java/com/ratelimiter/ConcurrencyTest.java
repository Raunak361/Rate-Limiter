package com.ratelimiter;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyTest {

    @Test
    void testingConcurrentRequest() throws InterruptedException {

        RateLimiter limiter = new RateLimiter();

        try {
            RateLimitConfig config = new RateLimitConfig(
                    RateLimitConfig.Policy.SLIDING_WINDOW,
                    10, 5000, 0, 0
            );

            AtomicInteger allowed = new AtomicInteger(0);
            AtomicInteger rejected = new AtomicInteger(0);

            Thread[] threads = new Thread[100];

            for (int i = 0; i < 100; i++) {

                threads[i] = new Thread(() -> {
                    RateLimitResult result = limiter.check(
                            "client-A",
                            "/chat",
                            config
                    );

                    if (result.allowed()) {
                        allowed.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                });

                threads[i].start();
            }

            for (Thread thread : threads) {
                thread.join();
            }

            assertEquals(10, allowed.get());
            assertEquals(90, rejected.get());

        } finally {
            limiter.shutdown();
        }
    }
}