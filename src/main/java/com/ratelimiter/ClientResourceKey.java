
package com.ratelimiter;

public record ClientResourceKey(
        String clientId,
        String endpoint
) {}
