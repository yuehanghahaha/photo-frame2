package com.renjian.liuyingpu.ratelimit;

public record RateLimitResult(
        boolean allowed,
        String name,
        int limit,
        int windowSeconds,
        long used,
        long remaining,
        long retryAfterSeconds
) {
    public static RateLimitResult disabled(String name) {
        return new RateLimitResult(true, name, Integer.MAX_VALUE, 0, 0, Integer.MAX_VALUE, 0);
    }
}
