
package com.ratelimiter;

import com.ratelimiter.algorithm.RateLimitAlgorithm;
import com.ratelimiter.algorithm.SlidingWindowAlgorithm;
import com.ratelimiter.algorithm.TokenBucketAlgorithm;

public class ClientState {

    private final RateLimitConfig config;
    private final RateLimitAlgorithm algorithm;

    public ClientState(RateLimitConfig config) {

        this.config = config;

        if (config.getPolicy() == RateLimitConfig.Policy.SLIDING_WINDOW) {
            this.algorithm = new SlidingWindowAlgorithm(config);
        } else {
            this.algorithm = new TokenBucketAlgorithm(config);
        }
    }

    public RateLimitResult check() {
        return algorithm.check();
    }

    public boolean matches(RateLimitConfig other) {

        return config.getPolicy() == other.getPolicy()
                && config.getLimit() == other.getLimit()
                && config.getWindowMs() == other.getWindowMs()
                && config.getCapacity() == other.getCapacity()
                && Double.compare(config.getRefillRate(),
                other.getRefillRate()) == 0;
    }
}
