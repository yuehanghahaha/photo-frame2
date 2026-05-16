package com.renjian.liuyingpu.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.admin.entity.AdminAuditLog;
import com.renjian.liuyingpu.admin.mapper.AdminAuditLogMapper;
import com.renjian.liuyingpu.common.TraceIds;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AdminAuditService {
    private static final Logger log = LoggerFactory.getLogger(AdminAuditService.class);

    private final AdminAuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    public AdminAuditService(AdminAuditLogMapper auditLogMapper, ObjectMapper objectMapper) {
        this.auditLogMapper = auditLogMapper;
        this.objectMapper = objectMapper;
    }

    public Page<AdminAuditLog> list(Long adminId, String action, int page, int size) {
        return auditLogMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<AdminAuditLog>()
                .eq(adminId != null, AdminAuditLog::getAdminId, adminId)
                .like(action != null && !action.isBlank(), AdminAuditLog::getAction, action)
                .orderByDesc(AdminAuditLog::getCreatedAt));
    }

    public void record(Long adminId,
                       String action,
                       String targetType,
                       Long targetId,
                       String ip,
                       String userAgent,
                       Object before,
                       Object after) {
        if (adminId == null) {
            return;
        }
        try {
            AdminAuditLog auditLog = new AdminAuditLog();
            auditLog.setAdminId(adminId);
            auditLog.setAction(action);
            auditLog.setTargetType(targetType);
            auditLog.setTargetId(targetId);
            auditLog.setRequestId(TraceIds.current());
            auditLog.setIp(ip);
            auditLog.setUserAgent(userAgent);
            auditLog.setBeforeJson(toJson(before));
            auditLog.setAfterJson(toJson(after));
            auditLog.setCreatedAt(LocalDateTime.now());
            auditLogMapper.insert(auditLog);
        } catch (Exception exception) {
            log.warn("Failed to write admin audit log: adminId={}, action={}", adminId, action, exception);
        }
    }

    public void recordRequest(Long adminId, HttpServletRequest request, int status, Exception exception) {
        if (!isMutation(request.getMethod())) {
            return;
        }
        record(
                adminId,
                actionOf(request),
                targetTypeOf(request),
                targetIdOf(request),
                clientIp(request),
                request.getHeader("User-Agent"),
                null,
                Map.of(
                        "method", request.getMethod(),
                        "path", request.getRequestURI(),
                        "status", status,
                        "error", exception == null ? "" : exception.getClass().getSimpleName()
                )
        );
    }

    private boolean isMutation(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
    }

    private String actionOf(HttpServletRequest request) {
        String path = request.getRequestURI().replaceFirst("^/api/admin/v1/?", "");
        String normalized = path.isBlank() ? "root" : path.replaceAll("\\d+", "{id}").replace('/', '.');
        return "admin." + request.getMethod().toLowerCase() + "." + normalized.replaceAll("^\\.+|\\.+$", "");
    }

    private String targetTypeOf(HttpServletRequest request) {
        String[] parts = request.getRequestURI().split("/");
        for (int i = 0; i < parts.length; i++) {
            if ("v1".equals(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }
        return "admin";
    }

    private Long targetIdOf(HttpServletRequest request) {
        String[] parts = request.getRequestURI().split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            try {
                return Long.parseLong(parts[i]);
            } catch (NumberFormatException ignored) {
                // Continue scanning.
            }
        }
        return null;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String toJson(Object value) throws JsonProcessingException {
        if (value == null) {
            return null;
        }
        return objectMapper.writeValueAsString(value);
    }
}
