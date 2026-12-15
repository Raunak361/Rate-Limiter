package com.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class RateLimiter {

    private final ConcurrentMap<ClientResourceKey, ClientState> states;

    public RateLimiter() {
        this.states = new ConcurrentHashMap<>();
    }

    public RateLimitResult check(
            String clientId,
            String endpoint,
            RateLimitConfig config) {

        ClientResourceKey key =
                new ClientResourceKey(clientId, endpoint);

        ClientState state = states.compute(key, (k, existing) -> {

            if (existing == null || !existing.matches(config)) {
                return new ClientState(config);
            }

            return existing;
        });

        return state.check();
    }

    public int getActiveKeys() {
        return states.size();
    }
}