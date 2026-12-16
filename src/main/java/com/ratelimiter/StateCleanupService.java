
package com.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class StateCleanupService implements AutoCloseable {

    private final ConcurrentMap<ClientResourceKey, ClientState> states;

    private final long inactivityTimeoutNanos;

    private final ScheduledExecutorService scheduler;

    public StateCleanupService(
            ConcurrentMap<ClientResourceKey, ClientState> states,
            long inactivityTimeoutMs,
            long cleanupIntervalMs) {

        this.states = states;

        this.inactivityTimeoutNanos =
                TimeUnit.MILLISECONDS.toNanos(inactivityTimeoutMs);

        this.scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(
                this::cleanupInactiveStates,
                cleanupIntervalMs,
                cleanupIntervalMs,
                TimeUnit.MILLISECONDS
        );
    }

    private void cleanupInactiveStates() {

        long currentTime = System.nanoTime();

        for (Map.Entry<ClientResourceKey, ClientState> entry
                : states.entrySet()) {

            ClientResourceKey key = entry.getKey();

            ClientState clientState = entry.getValue();

            long lastAccessTime = clientState.getLastAccessTime();

            long inactiveTime = currentTime - lastAccessTime;

            if (inactiveTime >= inactivityTimeoutNanos) {

                states.remove(key, clientState);
            }
        }
    }

    @Override
    public void close() {
        scheduler.shutdown();
    }
}
