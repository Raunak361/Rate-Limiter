
package com.ratelimiter.algorithm;

import com.ratelimiter.RateLimitResult;

public interface RateLimitAlgorithm {

    RateLimitResult check();
}
