package com.renjian.liuyingpu.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class SecurityStartupGuard implements ApplicationRunner {
    private static final String DEFAULT_TOKEN_SECRET = "dev-only-change-me";

    private final AppProperties appProperties;
    private final Environment environment;

    public SecurityStartupGuard(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean prod = Arrays.stream(environment.getActiveProfiles()).anyMatch("prod"::equalsIgnoreCase);
        if (!prod) {
            return;
        }
        if (appProperties.security().devBypassEnabled()) {
            throw new IllegalStateException("app.security.dev-bypass-enabled must be false in prod profile");
        }
        String tokenSecret = appProperties.security().tokenSecret();
        if (tokenSecret == null || tokenSecret.isBlank()
                || DEFAULT_TOKEN_SECRET.equals(tokenSecret)
                || tokenSecret.length() < 32) {
            throw new IllegalStateException("APP_TOKEN_SECRET must be set to a strong secret in prod profile");
        }
    }
}
