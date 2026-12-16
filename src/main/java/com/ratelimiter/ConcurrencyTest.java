package com.ratelimiter;

import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {

    public static void main(String[] args) throws InterruptedException {

        com.ratelimiter.RateLimiter limiter = new RateLimiter();

        com.ratelimiter.RateLimitConfig config = new RateLimitConfig(
                RateLimitConfig.Policy.SLIDING_WINDOW,
                10,
                5000,
                0,
                0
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

        System.out.println("Allowed: " + allowed.get());
        System.out.println("Rejected: " + rejected.get());
    }
}