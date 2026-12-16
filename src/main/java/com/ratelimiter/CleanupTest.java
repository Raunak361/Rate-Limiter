
package com.ratelimiter;

public class CleanupTest {

    public static void main(String[] args) throws InterruptedException {

        com.ratelimiter.RateLimiter limiter = new com.ratelimiter.RateLimiter();

        com.ratelimiter.RateLimitConfig config = new com.ratelimiter.RateLimitConfig(
                com.ratelimiter.RateLimitConfig.Policy.SLIDING_WINDOW,
                5,
                10000,
                0,
                0
        );

        System.out.println("Initially: " + limiter.getActiveKeys());

        // Create states for two clients
        limiter.check("client-A", "/chat", config);
        limiter.check("client-B", "/profile", config);

        System.out.println("After requests: " + limiter.getActiveKeys());

        // Wait for cleanup
        System.out.println("Waiting for cleanup...");
        Thread.sleep(5000);

        System.out.println("After cleanup: " + limiter.getActiveKeys());

        limiter.shutdown();
    }
}
