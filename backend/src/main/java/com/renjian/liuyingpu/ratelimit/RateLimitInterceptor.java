package com.renjian.liuyingpu.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    private static final RateLimitPlan AUTH_SMS_SEND = new RateLimitPlan("auth_sms_send", 5, 60);
    private static final RateLimitPlan AUTH_SMS_LOGIN = new RateLimitPlan("auth_sms_login", 10, 60);
    private static final RateLimitPlan ADMIN_LOGIN = new RateLimitPlan("admin_login", 10, 60);
    private static final RateLimitPlan UPLOAD_PREPARE = new RateLimitPlan("upload_prepare", 30, 60);
    private static final RateLimitPlan UPLOAD_COMPLETE = new RateLimitPlan("upload_complete", 60, 60);
    private static final RateLimitPlan COMMUNITY_POST = new RateLimitPlan("community_post", 10, 60);
    private static final RateLimitPlan COMMUNITY_COMMENT = new RateLimitPlan("community_comment", 20, 60);
    private static final RateLimitPlan COMMUNITY_REPORT = new RateLimitPlan("community_report", 10, 600);
    private static final RateLimitPlan USER_INTERACTION = new RateLimitPlan("user_interaction", 120, 60);
    private static final RateLimitPlan USER_RELATION = new RateLimitPlan("user_relation", 60, 60);
    private static final RateLimitPlan ADMIN_MUTATION = new RateLimitPlan("admin_mutation", 120, 60);

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    public RateLimitInterceptor(RateLimitService rateLimitService, ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        RateLimitPlan plan = planFor(request);
        if (plan == null) {
            return true;
        }
        RateLimitResult result = rateLimitService.hit(plan, identityFor(request, plan));
        writeHeaders(response, result);
        if (result.allowed()) {
            return true;
        }
        response.setStatus(ErrorCode.SYS_TOO_MANY_REQUESTS.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(
                ErrorCode.SYS_TOO_MANY_REQUESTS,
                Map.of(
                        "rule", result.name(),
                        "limit", result.limit(),
                        "windowSeconds", result.windowSeconds(),
                        "retryAfterSeconds", result.retryAfterSeconds()
                )
        )));
        return false;
    }

    public List<RateLimitPlan> plans() {
        return List.of(
                AUTH_SMS_SEND,
                AUTH_SMS_LOGIN,
                ADMIN_LOGIN,
                UPLOAD_PREPARE,
                UPLOAD_COMPLETE,
                COMMUNITY_POST,
                COMMUNITY_COMMENT,
                COMMUNITY_REPORT,
                USER_INTERACTION,
                USER_RELATION,
                ADMIN_MUTATION
        );
    }

    private RateLimitPlan planFor(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        if ("POST".equals(method) && "/api/v1/auth/sms/send".equals(path)) {
            return AUTH_SMS_SEND;
        }
        if ("POST".equals(method) && "/api/v1/auth/sms/login".equals(path)) {
            return AUTH_SMS_LOGIN;
        }
        if ("POST".equals(method) && "/api/admin/v1/auth/login".equals(path)) {
            return ADMIN_LOGIN;
        }
        if ("POST".equals(method) && "/api/v1/uploads/prepare".equals(path)) {
            return UPLOAD_PREPARE;
        }
        if ("POST".equals(method) && path.matches("^/api/v1/uploads/\\d+/complete$")) {
            return UPLOAD_COMPLETE;
        }
        if ("POST".equals(method) && "/api/v1/posts".equals(path)) {
            return COMMUNITY_POST;
        }
        if ("POST".equals(method) && path.matches("^/api/v1/posts/\\d+/comments$")) {
            return COMMUNITY_COMMENT;
        }
        if ("POST".equals(method) && "/api/v1/reports".equals(path)) {
            return COMMUNITY_REPORT;
        }
        if (isUserInteraction(method, path)) {
            return USER_INTERACTION;
        }
        if (isUserRelation(method, path)) {
            return USER_RELATION;
        }
        if (path.startsWith("/api/admin/") && !path.startsWith("/api/admin/v1/auth/") && isMutation(method)) {
            return ADMIN_MUTATION;
        }
        return null;
    }

    private boolean isUserInteraction(String method, String path) {
        if (!("POST".equals(method) || "DELETE".equals(method))) {
            return false;
        }
        return path.matches("^/api/v1/posts/\\d+/(like|favorite)$")
                || path.matches("^/api/v1/learning/articles/\\d+/(like|favorite)$");
    }

    private boolean isUserRelation(String method, String path) {
        if (!"POST".equals(method)) {
            return false;
        }
        return path.matches("^/api/v1/users/\\d+/(follow|unfollow|force-upgrade)$");
    }

    private boolean isMutation(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
    }

    private String identityFor(HttpServletRequest request, RateLimitPlan plan) {
        if (plan == ADMIN_MUTATION) {
            Long adminId = CurrentUserContext.get().adminId();
            return adminId == null ? "ip:" + clientIp(request) : "admin:" + adminId;
        }
        if (plan == AUTH_SMS_SEND || plan == AUTH_SMS_LOGIN || plan == ADMIN_LOGIN) {
            return "ip:" + clientIp(request);
        }
        Long userId = CurrentUserContext.get().userId();
        return userId == null ? "ip:" + clientIp(request) : "user:" + userId;
    }

    private void writeHeaders(HttpServletResponse response, RateLimitResult result) {
        response.setHeader("X-RateLimit-Rule", result.name());
        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));
        if (!result.allowed()) {
            response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
