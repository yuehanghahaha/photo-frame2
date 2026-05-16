package com.renjian.liuyingpu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.renjian.liuyingpu.ratelimit.RateLimitInterceptor;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final AdminSecurityInterceptor adminSecurityInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;

    public WebMvcConfig(AdminSecurityInterceptor adminSecurityInterceptor,
                        RateLimitInterceptor rateLimitInterceptor) {
        this.adminSecurityInterceptor = adminSecurityInterceptor;
        this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**");
        registry.addInterceptor(adminSecurityInterceptor)
                .addPathPatterns("/api/admin/**");
    }
}
