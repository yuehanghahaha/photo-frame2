package com.renjian.liuyingpu.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String incoming = request.getHeader("X-Trace-Id");
        if (incoming != null && !incoming.isBlank()) {
            MDC.put(TraceIds.TRACE_ID, incoming);
        } else {
            TraceIds.ensure();
        }
        response.setHeader("X-Trace-Id", TraceIds.current());
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TraceIds.TRACE_ID);
        }
    }
}
