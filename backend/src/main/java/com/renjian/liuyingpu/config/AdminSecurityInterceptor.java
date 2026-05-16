package com.renjian.liuyingpu.config;

import com.renjian.liuyingpu.admin.service.AdminAuditService;
import com.renjian.liuyingpu.admin.service.AdminSecurityService;
import com.renjian.liuyingpu.common.CurrentUserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminSecurityInterceptor implements HandlerInterceptor {
    private final AdminSecurityService adminSecurityService;
    private final AdminAuditService adminAuditService;

    public AdminSecurityInterceptor(AdminSecurityService adminSecurityService, AdminAuditService adminAuditService) {
        this.adminSecurityService = adminSecurityService;
        this.adminAuditService = adminAuditService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        adminSecurityService.assertAllowed(request);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception exception) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/admin/") || path.startsWith("/api/admin/v1/auth/")) {
            return;
        }
        adminAuditService.recordRequest(CurrentUserContext.get().adminId(), request, response.getStatus(), exception);
    }
}
