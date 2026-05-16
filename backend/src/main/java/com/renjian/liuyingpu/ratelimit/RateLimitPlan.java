package com.renjian.liuyingpu.ratelimit;

public record RateLimitPlan(
        String name,
        int limit,
        int windowSeconds
) {
}
