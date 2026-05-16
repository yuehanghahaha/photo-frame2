package com.renjian.liuyingpu.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.renjian.liuyingpu.admin.entity.AdminUser;
import com.renjian.liuyingpu.admin.mapper.AdminUserMapper;
import com.renjian.liuyingpu.auth.service.AuthTokenService;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.config.AppProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminAuthService {
    private final AdminUserMapper adminUserMapper;
    private final AuthTokenService authTokenService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;
    private final AdminSecurityService adminSecurityService;
    private final AdminAuditService adminAuditService;

    public AdminAuthService(AdminUserMapper adminUserMapper,
                            AuthTokenService authTokenService,
                            PasswordEncoder passwordEncoder,
                            AppProperties appProperties,
                            AdminSecurityService adminSecurityService,
                            AdminAuditService adminAuditService) {
        this.adminUserMapper = adminUserMapper;
        this.authTokenService = authTokenService;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
        this.adminSecurityService = adminSecurityService;
        this.adminAuditService = adminAuditService;
    }

    @Transactional
    public Map<String, Object> login(String username, String password, String ip) {
        String normalizedUsername = username == null ? "" : username.trim();
        if (appProperties.security().devBypassEnabled()
                && "admin".equals(normalizedUsername)
                && "admin123456".equals(password)) {
            adminAuditService.record(1L, "admin.auth.login", "admin_users", 1L, ip, null, null, Map.of("devAccount", true));
            return tokenResponse(1L, "admin", "开发管理员", true);
        }

        AdminUser adminUser = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, normalizedUsername)
                .isNull(AdminUser::getDeletedAt)
                .last("LIMIT 1"));
        if (adminUser == null || !"ACTIVE".equals(adminUser.getStatus())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("username", normalizedUsername));
        }
        if (adminUser.getPasswordHash() == null || adminUser.getPasswordHash().isBlank()
                || !passwordEncoder.matches(password, adminUser.getPasswordHash())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("username", normalizedUsername));
        }
        adminUser.setLastLoginAt(LocalDateTime.now());
        adminUser.setLastLoginIp(ip);
        adminUser.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.updateById(adminUser);
        adminAuditService.record(adminUser.getId(), "admin.auth.login", "admin_users", adminUser.getId(), ip, null, null, Map.of("devAccount", false));
        return tokenResponse(adminUser.getId(), adminUser.getUsername(), adminUser.getDisplayName(), false);
    }

    public Map<String, Object> refresh(String refreshToken) {
        Long adminId = authTokenService.parseAdminRefreshToken(refreshToken);
        if (appProperties.security().devBypassEnabled() && Long.valueOf(1L).equals(adminId)) {
            return Map.of("accessToken", authTokenService.createAdminAccessToken(adminId));
        }
        AdminUser adminUser = adminUserMapper.selectById(adminId);
        if (adminUser == null || adminUser.getDeletedAt() != null || !"ACTIVE".equals(adminUser.getStatus())) {
            throw new BizException(ErrorCode.AUTH_TOKEN_INVALID, Map.of("adminId", adminId));
        }
        return Map.of("accessToken", authTokenService.createAdminAccessToken(adminId));
    }

    public Map<String, Object> session() {
        Long adminId = CurrentUserContext.get().adminId();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("authenticated", adminId != null);
        data.put("adminId", adminId);
        data.put("devBypass", CurrentUserContext.get().devBypass());
        data.put("permissions", adminSecurityService.currentPermissions());
        return data;
    }

    private Map<String, Object> tokenResponse(Long adminId, String username, String displayName, boolean devAccount) {
        return Map.of(
                "adminId", adminId,
                "username", username,
                "displayName", displayName,
                "devAccount", devAccount,
                "accessToken", authTokenService.createAdminAccessToken(adminId),
                "refreshToken", authTokenService.createAdminRefreshToken(adminId)
        );
    }
}
