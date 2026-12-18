package com.ratelimiter;

import com.ratelimiter.algorithm.RateLimitAlgorithm;
import com.ratelimiter.algorithm.TokenBucketAlgorithm;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.function.Try;

import static org.junit.jupiter.api.Assertions.*;

public class TokenBucketAlgorithmTest {



    @Test
    void shouldAllowWhenTokenAvailable() throws InterruptedException{

        RateLimitConfig config = new RateLimitConfig(
                RateLimitConfig.Policy.TOKEN_BUCKET
                ,3,3,3,1
        );

        TokenBucketAlgorithm algorithm = new TokenBucketAlgorithm(config);

        RateLimitResult first = algorithm.check();
        assertTrue(first.allowed());
        assertEquals(2,first.remaining());

        RateLimitResult second = algorithm.check();
        assertTrue(second.allowed());
        assertEquals(1,second.remaining());

        RateLimitResult third = algorithm.check();
        assertTrue(third.allowed());
        assertEquals(0,third.remaining());

        RateLimitResult fourth = algorithm.check();
        assertFalse(fourth.allowed());
        assertEquals(0,fourth.remaining());

        Thread.sleep(1001);

        RateLimitResult fifth = algorithm.check();
        assertTrue(fifth.allowed());
        assertEquals(0,fifth.remaining());//0 because refilled token is consumed by fifth

    }
}
