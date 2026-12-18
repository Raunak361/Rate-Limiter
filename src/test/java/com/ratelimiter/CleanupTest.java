package com.ratelimiter;

import org.junit.jupiter.api.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.jupiter.api.Assertions.*;

class CleanupTest {

    @Test
    void shouldRemoveInactiveStatesAndKeepRecentlyAccessedStates()
            throws InterruptedException {

        ConcurrentMap<ClientResourceKey, ClientState> states =
                new ConcurrentHashMap<>();

        RateLimitConfig config = new RateLimitConfig(
                RateLimitConfig.Policy.SLIDING_WINDOW,
                5, 10000, 0, 0
        );

        ClientResourceKey keyA = new ClientResourceKey("client-A", "/chat");
        ClientResourceKey keyB = new ClientResourceKey("client-B", "/chat");

        ClientState stateA = new ClientState(config);
        ClientState stateB = new ClientState(config);

        states.put(keyA, stateA);
        states.put(keyB, stateB);

        try (StateCleanupService cleanup =
                     new StateCleanupService(states, 1000, 100)) {

            Thread.sleep(700);

            stateB.check();

            assertEquals(2, states.size());

            waitUntilRemoved(states, keyA);

            assertFalse(states.containsKey(keyA));
            assertTrue(states.containsKey(keyB));

            waitUntilRemoved(states, keyB);

            assertTrue(states.isEmpty());
        }
    }

    private void waitUntilRemoved(
            ConcurrentMap<ClientResourceKey, ClientState> states,
            ClientResourceKey key
    ) throws InterruptedException {

        long deadline = System.nanoTime() + 3000_000_000L;

        while (states.containsKey(key) && System.nanoTime() < deadline) {
            Thread.sleep(50);
        }

        assertFalse(states.containsKey(key),
                "Client state was not removed by cleanup");
    }
}