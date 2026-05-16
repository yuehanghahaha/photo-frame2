package com.renjian.liuyingpu.admin;

import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.ratelimit.RateLimitInterceptor;
import com.renjian.liuyingpu.ratelimit.RateLimitPlan;
import com.renjian.liuyingpu.ratelimit.RateLimitProperties;
import com.renjian.liuyingpu.ratelimit.RateLimitService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/v1/security/rate-limits")
public class AdminRateLimitController {
    private final RateLimitProperties properties;
    private final RateLimitService rateLimitService;
    private final RateLimitInterceptor rateLimitInterceptor;

    public AdminRateLimitController(RateLimitProperties properties,
                                    RateLimitService rateLimitService,
                                    RateLimitInterceptor rateLimitInterceptor) {
        this.properties = properties;
        this.rateLimitService = rateLimitService;
        this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> overview() {
        List<RateLimitPlan> rules = rateLimitInterceptor.plans().stream()
                .sorted(Comparator.comparing(RateLimitPlan::name))
                .toList();
        return ApiResponse.ok(Map.of(
                "enabled", properties.enabled(),
                "localFallbackEnabled", properties.localFallbackEnabled(),
                "redisAvailable", rateLimitService.redisAvailable(),
                "localCounterSize", rateLimitService.localCounterSize(),
                "stats", rateLimitService.statsSnapshot(),
                "rules", rules
        ));
    }
}
