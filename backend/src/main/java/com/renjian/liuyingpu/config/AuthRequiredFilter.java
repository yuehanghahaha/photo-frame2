package com.renjian.liuyingpu.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 30)
public class AuthRequiredFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper;

    public AuthRequiredFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        if (requiresAuth(path) && CurrentUserContext.get().userId() == null) {
            response.setStatus(ErrorCode.SYS_UNAUTHENTICATED.status().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(ErrorCode.SYS_UNAUTHENTICATED, null)));
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean requiresAuth(String path) {
        return path.startsWith("/api/v1/")
                && !path.startsWith("/api/v1/auth/")
                && !path.startsWith("/api/v1/bootstrap");
    }
}
