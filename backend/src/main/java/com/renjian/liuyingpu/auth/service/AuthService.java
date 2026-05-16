package com.renjian.liuyingpu.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.renjian.liuyingpu.auth.entity.VerificationCode;
import com.renjian.liuyingpu.auth.mapper.VerificationCodeMapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.AppProperties;
import com.renjian.liuyingpu.user.entity.User;
import com.renjian.liuyingpu.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;

@Service
public class AuthService {
    private final VerificationCodeMapper verificationCodeMapper;
    private final UserMapper userMapper;
    private final AuthTokenService authTokenService;
    private final AppProperties appProperties;

    public AuthService(VerificationCodeMapper verificationCodeMapper,
                       UserMapper userMapper,
                       AuthTokenService authTokenService,
                       AppProperties appProperties) {
        this.verificationCodeMapper = verificationCodeMapper;
        this.userMapper = userMapper;
        this.authTokenService = authTokenService;
        this.appProperties = appProperties;
    }

    @Transactional
    public Map<String, Object> sendSms(String phone) {
        LocalDateTime now = LocalDateTime.now();
        String code = appProperties.security().devBypassEnabled() ? "123456" : randomCode();
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setScene("LOGIN");
        verificationCode.setPhone(phone);
        verificationCode.setCodeHash(hash(phone, code));
        verificationCode.setStatus("ACTIVE");
        verificationCode.setSendChannel("SMS");
        verificationCode.setExpiresAt(now.plusSeconds(appProperties.security().smsCodeTtlSeconds()));
        verificationCode.setAttemptCount(0);
        verificationCode.setExtensionJson("{}");
        verificationCode.setCreatedAt(now);
        verificationCodeMapper.insert(verificationCode);
        return Map.of(
                "sent", true,
                "ttlSeconds", appProperties.security().smsCodeTtlSeconds(),
                "devCode", appProperties.security().devBypassEnabled() ? code : ""
        );
    }

    @Transactional
    public Map<String, Object> login(String phone, String code) {
        VerificationCode latest = verificationCodeMapper.selectOne(new LambdaQueryWrapper<VerificationCode>()
                .eq(VerificationCode::getPhone, phone)
                .eq(VerificationCode::getScene, "LOGIN")
                .eq(VerificationCode::getStatus, "ACTIVE")
                .orderByDesc(VerificationCode::getCreatedAt)
                .last("LIMIT 1"));
        if (latest == null) {
            throw new BizException(ErrorCode.AUTH_SMS_INVALID);
        }
        if (latest.getExpiresAt().isBefore(LocalDateTime.now())) {
            latest.setStatus("EXPIRED");
            verificationCodeMapper.updateById(latest);
            throw new BizException(ErrorCode.AUTH_SMS_EXPIRED);
        }
        latest.setAttemptCount((latest.getAttemptCount() == null ? 0 : latest.getAttemptCount()) + 1);
        if (!hash(phone, code).equals(latest.getCodeHash())) {
            verificationCodeMapper.updateById(latest);
            throw new BizException(ErrorCode.AUTH_SMS_INVALID);
        }
        latest.setStatus("USED");
        latest.setUsedAt(LocalDateTime.now());
        verificationCodeMapper.updateById(latest);

        User user = ensureUser(phone);
        return Map.of(
                "accessToken", authTokenService.createAccessToken(user.getId()),
                "refreshToken", authTokenService.createRefreshToken(user.getId()),
                "user", Map.of(
                        "id", user.getId(),
                        "nickname", user.getNickname(),
                        "forceLevel", user.getForceLevel(),
                        "forcePoints", user.getForcePoints()
                )
        );
    }

    public Map<String, Object> refresh(String refreshToken) {
        Long userId = authTokenService.parseRefreshToken(refreshToken);
        return Map.of("accessToken", authTokenService.createAccessToken(userId));
    }

    private User ensureUser(String phone) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone).last("LIMIT 1"));
        if (existing != null) {
            existing.setLastActiveAt(LocalDateTime.now());
            existing.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(existing);
            return existing;
        }
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername("u" + phone);
        user.setPhone(phone);
        user.setNickname("留影用户" + phone.substring(phone.length() - 4));
        user.setStatus("ACTIVE");
        user.setUserType("NORMAL");
        user.setEliteStatus("NONE");
        user.setCreatorStatus("NONE");
        user.setMembershipLevel("FREE");
        user.setForcePoints(0L);
        user.setForceLevel(1);
        user.setFollowingCount(0L);
        user.setFollowerCount(0L);
        user.setPostCount(0L);
        user.setLearningArticleCount(0L);
        user.setCustomTemplateCount(0L);
        user.setLastActiveAt(now);
        user.setSettingsJson("{}");
        user.setExtensionJson("{}");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setVersion(0);
        userMapper.insert(user);
        return user;
    }

    private String randomCode() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    private String hash(String phone, String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest((phone + ":" + code + ":" + appProperties.security().tokenSecret()).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new BizException(ErrorCode.SYS_UNKNOWN, Map.of("stage", "sms-hash"));
        }
    }
}
