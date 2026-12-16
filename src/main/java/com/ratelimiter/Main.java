
package com.ratelimiter;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        RateLimiter limiter = new RateLimiter();

        RateLimitConfig slidingConfig = new RateLimitConfig(
                RateLimitConfig.Policy.SLIDING_WINDOW,
                3,
                5000,
                0,
                0
        );

        RateLimitConfig tokenConfig = new RateLimitConfig(
                RateLimitConfig.Policy.TOKEN_BUCKET,
                0,
                0,
                3,
                1.0
        );

        System.out.println("SLIDING WINDOW");

        for (int i = 1; i <= 4; i++) {

            RateLimitResult result = limiter.check(
                    "client-A",
                    "/chat",
                    slidingConfig
            );

            System.out.println(
                    "Request " + i +
                            " | Allowed: " + result.allowed() +
                            " | Remaining: " + result.remaining() +
                            " | Reset: " + result.resetAfterMs() + " ms"
            );
        }

        System.out.println("\nTOKEN BUCKET");

        for (int i = 1; i <= 4; i++) {

            RateLimitResult result = limiter.check(
                    "client-B",
                    "/chat",
                    tokenConfig
            );

            System.out.println(
                    "Request " + i +
                            " | Allowed: " + result.allowed() +
                            " | Remaining: " + result.remaining() +
                            " | Reset: " + result.resetAfterMs() + " ms"
            );
        }

        System.out.println("\nActive keys: " + limiter.getActiveKeys());

        System.out.println("\nINDEPENDENT CLIENT STATES");

        RateLimitResult r1 = limiter.check(
                "client-A", "/profile", slidingConfig
        );

        RateLimitResult r2 = limiter.check(
                "client-B", "/chat", slidingConfig
        );

        System.out.println("Client A /profile: " + r1);
        System.out.println("Client B /chat: " + r2);

        System.out.println("Active keys: " + limiter.getActiveKeys());

        System.out.println("--------------------------------------------------------------------");

        System.out.println("\nSLIDING WINDOW RECOVERY");

        RateLimiter testLimiter = new RateLimiter();

        for (int i = 1; i <= 4; i++) {
            RateLimitResult result = testLimiter.check(
                    "client-C",
                    "/chat",
                    slidingConfig
            );

            System.out.println("Request " + i + ": " + result);
        }

        System.out.println("Waiting 5 seconds...");

        Thread.sleep(5000);

        RateLimitResult result = testLimiter.check(
                "client-C",
                "/chat",
                slidingConfig
        );

        System.out.println("After waiting: " + result);
        System.out.println("\nTOKEN BUCKET RECOVERY");

        RateLimiter testLimiter1 = new RateLimiter();

        RateLimitConfig config = new RateLimitConfig(
                RateLimitConfig.Policy.TOKEN_BUCKET,
                0,
                0,
                3,
                1.0
        );

        for (int i = 1; i <= 4; i++) {
            RateLimitResult result1 = testLimiter.check(
                    "client-D",
                    "/chat",
                    config
            );

            System.out.println("Request " + i + ": " + result1);
        }

        System.out.println("Waiting 2 seconds...");

        Thread.sleep(2000);

        RateLimitResult result1 = testLimiter1.check(
                "client-D",
                "/chat",
                config
        );

        System.out.println("After waiting: " + result1);

        System.out.println("\nRATE LIMITER STATISTICS");

        System.out.println(
                "Total Allowed: " + limiter.getStats().getTotalAllowed()
        );

        System.out.println(
                "Total Rejected: " + limiter.getStats().getTotalRejected()
        );

        System.out.println(
                "Active Keys: " + limiter.getActiveKeys()
        );
    }
}
