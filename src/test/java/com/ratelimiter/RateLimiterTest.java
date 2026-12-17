package com.ratelimiter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RateLimiterTest {
    @Test
    public void myFirstTest(){
        System.out.println("wrote my first junit test");
    }
    @Test
    void shouldAcceptRequestWhenLimitIsNotReached(){
        RateLimiter limiter = new RateLimiter();
        try{
                RateLimitConfig config = new RateLimitConfig(
                    RateLimitConfig.Policy.SLIDING_WINDOW,
                        3,1000L,3,1
                );
                RateLimitResult result = limiter.check("client-A", "/chat",config);
                assertTrue(result.allowed());
                assertEquals(2,result.remaining());
        }finally {
            limiter.shutdown();
        }
    }

    @Test
    void shouldRejectRequestWhenLimitIsReached(){
        RateLimiter limiter = new RateLimiter();
        try{
            RateLimitConfig config = new RateLimitConfig(
                    RateLimitConfig.Policy.SLIDING_WINDOW,
                    3,1000L,3,1
            );
            limiter.check("client-A", "/chat",config);
            limiter.check("client-A", "/chat",config);
            limiter.check("client-A", "/chat",config);
            limiter.check("client-A", "/chat",config);
            RateLimitResult result = limiter.check("client-A", "/chat",config);
            assertFalse(result.allowed());
            assertEquals(0,result.remaining());
        }finally {
            limiter.shutdown();
        }
    }
    @Test
    void shouldReturnSizeOfMap(){
        RateLimiter limiter = new RateLimiter();
        try{
            RateLimitConfig config = new RateLimitConfig(
                    RateLimitConfig.Policy.SLIDING_WINDOW,
                    3,1000L,3,1
            );
            limiter.check("client-A", "/chat",config);
            limiter.check("client-B", "/chat",config);
            limiter.check("client-A", "/chat",config);
            limiter.check("client-c", "/chat",config);

            int i = limiter.getActiveKeys();
            assertEquals(3,i);

        }finally {
            limiter.shutdown();
        }

    }
}
