package com.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class RateLimiter {

    private final ConcurrentMap<ClientResourceKey, ClientState> states;
    private final Stats stats = new Stats();
    private final StateCleanupService cleanupService;

    public RateLimiter() {
        this.states = new ConcurrentHashMap<>();
        this.cleanupService = new StateCleanupService(
                states,
                3000,  // Remove states inactive for 3 seconds
                1000   // Run cleanup every 1 second
        );
    }

    public void shutdown() {
        cleanupService.close();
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

        RateLimitResult result = state.check();

        if (result.allowed()) {
            stats.recordAllowed();
        } else {
            stats.recordRejected();
        }

        return result;
    }

    public int getActiveKeys() {
        return states.size();
    }
    public Stats getStats() {
        return stats;
    }
}