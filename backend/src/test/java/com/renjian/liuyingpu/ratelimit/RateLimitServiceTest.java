package com.renjian.liuyingpu.ratelimit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitServiceTest {
    @Mock
    private StringRedisTemplate redisTemplate;

    @Test
    void localFallbackStillLimitsRequestsWhenRedisIsUnavailable() {
        when(redisTemplate.opsForValue()).thenThrow(new RuntimeException("redis down"));
        RateLimitService service = new RateLimitService(redisTemplate, new RateLimitProperties(true, true));
        RateLimitPlan plan = new RateLimitPlan("unit_test", 2, 60);

        assertTrue(service.hit(plan, "user:1").allowed());
        assertTrue(service.hit(plan, "user:1").allowed());
        assertFalse(service.hit(plan, "user:1").allowed());
    }

    @Test
    void disabledRateLimitAlwaysAllows() {
        RateLimitService service = new RateLimitService(redisTemplate, new RateLimitProperties(false, true));

        assertTrue(service.hit(new RateLimitPlan("unit_test", 0, 60), "user:1").allowed());
    }
}
