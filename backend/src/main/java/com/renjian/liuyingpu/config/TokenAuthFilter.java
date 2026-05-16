package com.renjian.liuyingpu.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.auth.service.AuthTokenService;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.common.BizException;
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
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class TokenAuthFilter extends OncePerRequestFilter {
    private final AuthTokenService authTokenService;
    private final ObjectMapper objectMapper;

    public TokenAuthFilter(AuthTokenService authTokenService, ObjectMapper objectMapper) {
        this.authTokenService = authTokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                CurrentUserContext.set(authTokenService.parseAccessToken(authorization.substring("Bearer ".length()).trim()));
            } catch (BizException exception) {
                writeAuthFailure(response, exception.errorCode());
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private void writeAuthFailure(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(errorCode.status().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(errorCode, null)));
    }
}
