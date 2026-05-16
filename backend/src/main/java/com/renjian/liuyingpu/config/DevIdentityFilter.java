package com.renjian.liuyingpu.config;

import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.CurrentUserContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class DevIdentityFilter extends OncePerRequestFilter {
    private final AppProperties appProperties;

    public DevIdentityFilter(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (appProperties.security().devBypassEnabled() && CurrentUserContext.get().userId() == null) {
                Long userId = parseLong(request.getHeader("X-Dev-User-Id"), 1000001L);
                Long adminId = parseLong(request.getHeader("X-Dev-Admin-Id"), 1L);
                CurrentUserContext.set(new CurrentUser(userId, adminId, true));
            }
            filterChain.doFilter(request, response);
        } finally {
            CurrentUserContext.clear();
        }
    }

    private Long parseLong(String value, Long fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
