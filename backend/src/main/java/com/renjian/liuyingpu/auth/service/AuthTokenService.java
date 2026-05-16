package com.renjian.liuyingpu.auth.service;

import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.AppProperties;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthTokenService {
    private static final String PREFIX = "rjlp";

    private final AppProperties appProperties;

    public AuthTokenService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public String createAccessToken(Long userId) {
        return createToken(userId, null, "ACCESS", Instant.now().plusSeconds(appProperties.security().accessTokenTtlMinutes() * 60L));
    }

    public String createRefreshToken(Long userId) {
        return createToken(userId, null, "REFRESH", Instant.now().plusSeconds(appProperties.security().refreshTokenTtlDays() * 86400L));
    }

    public String createAdminAccessToken(Long adminId) {
        return createToken(null, adminId, "ADMIN_ACCESS", Instant.now().plusSeconds(appProperties.security().accessTokenTtlMinutes() * 60L));
    }

    public String createAdminRefreshToken(Long adminId) {
        return createToken(null, adminId, "ADMIN_REFRESH", Instant.now().plusSeconds(appProperties.security().refreshTokenTtlDays() * 86400L));
    }

    public CurrentUser parseAccessToken(String token) {
        TokenPayload payload = parse(token);
        if (!"ACCESS".equals(payload.type()) && !"ADMIN_ACCESS".equals(payload.type())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("type", payload.type()));
        }
        return new CurrentUser(payload.userId(), payload.adminId(), false);
    }

    public Long parseRefreshToken(String token) {
        TokenPayload payload = parse(token);
        if (!"REFRESH".equals(payload.type())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("type", payload.type()));
        }
        return payload.userId();
    }

    public Long parseAdminRefreshToken(String token) {
        TokenPayload payload = parse(token);
        if (!"ADMIN_REFRESH".equals(payload.type())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("type", payload.type()));
        }
        return payload.adminId();
    }

    private String createToken(Long userId, Long adminId, String type, Instant expiresAt) {
        String payload = "%s:%s:%s:%d:%s".formatted(
                userId == null ? "" : userId,
                adminId == null ? "" : adminId,
                type,
                expiresAt.getEpochSecond(),
                UUID.randomUUID()
        );
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return PREFIX + "." + encoded + "." + signature(encoded);
    }

    private TokenPayload parse(String token) {
        if (token == null || token.isBlank()) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3 || !PREFIX.equals(parts[0])) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        String expected = signature(parts[1]);
        if (!MessageDigestTiming.safeEquals(expected, parts[2])) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        String[] values = payload.split(":", -1);
        if (values.length != 5) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        long expiresAt = Long.parseLong(values[3]);
        if (Instant.now().getEpochSecond() > expiresAt) {
            throw new BizException(ErrorCode.AUTH_TOKEN_EXPIRED);
        }
        Long userId = values[0].isBlank() ? null : Long.parseLong(values[0]);
        Long adminId = values[1].isBlank() ? null : Long.parseLong(values[1]);
        return new TokenPayload(userId, adminId, values[2], expiresAt);
    }

    private String signature(String encodedPayload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appProperties.security().tokenSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(encodedPayload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception ex) {
            throw new BizException(ErrorCode.SYS_UNKNOWN, Map.of("stage", "token-sign"));
        }
    }

    private record TokenPayload(Long userId, Long adminId, String type, long expiresAt) {
    }

    private static final class MessageDigestTiming {
        private MessageDigestTiming() {
        }

        static boolean safeEquals(String left, String right) {
            byte[] a = left.getBytes(StandardCharsets.UTF_8);
            byte[] b = right.getBytes(StandardCharsets.UTF_8);
            if (a.length != b.length) {
                return false;
            }
            int result = 0;
            for (int i = 0; i < a.length; i++) {
                result |= a[i] ^ b[i];
            }
            return result == 0;
        }
    }
}
