package com.renjian.liuyingpu.ratelimit;

import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.TimeUnit;

@Service
public class RateLimitService {
    private static final Logger log = LoggerFactory.getLogger(RateLimitService.class);

    private final StringRedisTemplate redisTemplate;
    private final RateLimitProperties properties;
    private final ConcurrentHashMap<String, LocalCounter> localCounters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, HitStats> stats = new ConcurrentHashMap<>();

    public RateLimitService(StringRedisTemplate redisTemplate, RateLimitProperties properties) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    public RateLimitResult hit(RateLimitPlan plan, String identity) {
        if (!properties.enabled()) {
            return RateLimitResult.disabled(plan.name());
        }
        String key = key(plan, identity);
        try {
            Long used = redisTemplate.opsForValue().increment(key);
            if (used != null && used == 1L) {
                redisTemplate.expire(key, Duration.ofSeconds(plan.windowSeconds()));
            }
            long retryAfterSeconds = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (retryAfterSeconds < 0) {
                retryAfterSeconds = plan.windowSeconds();
            }
            RateLimitResult result = result(plan, used == null ? 1L : used, retryAfterSeconds);
            record(plan.name(), result.allowed());
            return result;
        } catch (RuntimeException exception) {
            if (!properties.localFallbackEnabled()) {
                throw new BizException(ErrorCode.SYS_TOO_MANY_REQUESTS, Map.of("stage", "redis-rate-limit-unavailable"));
            }
            log.warn("Redis rate limit unavailable, using local fallback: plan={}, identity={}, reason={}", plan.name(), identity, exception.getMessage());
            log.debug("Redis rate limit fallback detail", exception);
            RateLimitResult result = localHit(plan, key);
            record(plan.name(), result.allowed());
            return result;
        }
    }

    public boolean redisAvailable() {
        try (RedisConnection connection = redisTemplate.getConnectionFactory().getConnection()) {
            String pong = connection.ping();
            return "PONG".equalsIgnoreCase(pong);
        } catch (RuntimeException exception) {
            log.warn("Redis health check failed: {}", exception.getMessage());
            log.debug("Redis health check detail", exception);
            return false;
        }
    }

    public int localCounterSize() {
        cleanupExpired(Instant.now().getEpochSecond());
        return localCounters.size();
    }

    public Map<String, Map<String, Long>> statsSnapshot() {
        return stats.entrySet().stream().collect(java.util.stream.Collectors.toMap(
                Map.Entry::getKey,
                entry -> Map.of(
                        "hits", entry.getValue().hits.get(),
                        "blocked", entry.getValue().blocked.get()
                )
        ));
    }

    private RateLimitResult localHit(RateLimitPlan plan, String key) {
        long now = Instant.now().getEpochSecond();
        LocalCounter counter = localCounters.compute(key, (ignored, current) -> {
            if (current == null || current.expiresAtEpochSecond <= now) {
                return new LocalCounter(1, now + plan.windowSeconds());
            }
            current.used++;
            return current;
        });
        cleanupExpired(now);
        return result(plan, counter.used, Math.max(1, counter.expiresAtEpochSecond - now));
    }

    private RateLimitResult result(RateLimitPlan plan, long used, long retryAfterSeconds) {
        long remaining = Math.max(0, plan.limit() - used);
        return new RateLimitResult(
                used <= plan.limit(),
                plan.name(),
                plan.limit(),
                plan.windowSeconds(),
                used,
                remaining,
                used <= plan.limit() ? 0 : retryAfterSeconds
        );
    }

    private String key(RateLimitPlan plan, String identity) {
        String normalizedIdentity = identity == null || identity.isBlank() ? "anonymous" : identity.replaceAll("[^a-zA-Z0-9:_@.-]", "_");
        return "rjlp:rate-limit:" + plan.name() + ":" + normalizedIdentity;
    }

    private void cleanupExpired(long now) {
        if (localCounters.size() < 4096) {
            return;
        }
        localCounters.entrySet().removeIf(entry -> entry.getValue().expiresAtEpochSecond <= now);
    }

    private void record(String planName, boolean allowed) {
        HitStats item = stats.computeIfAbsent(planName, ignored -> new HitStats());
        item.hits.incrementAndGet();
        if (!allowed) {
            item.blocked.incrementAndGet();
        }
    }

    private static final class LocalCounter {
        private long used;
        private final long expiresAtEpochSecond;

        private LocalCounter(long used, long expiresAtEpochSecond) {
            this.used = used;
            this.expiresAtEpochSecond = expiresAtEpochSecond;
        }
    }

    private static final class HitStats {
        private final AtomicLong hits = new AtomicLong();
        private final AtomicLong blocked = new AtomicLong();
    }
}
