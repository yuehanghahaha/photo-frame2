package com.renjian.liuyingpu.admin.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.renjian.liuyingpu.admin.entity.AdminUser;
import com.renjian.liuyingpu.admin.mapper.AdminUserMapper;
import com.renjian.liuyingpu.auth.service.AuthTokenService;
import com.renjian.liuyingpu.config.AppProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAuthServiceTest {
    private static final String SECRET = "12345678901234567890123456789012";

    @Mock
    private AdminUserMapper adminUserMapper;
    @Mock
    private AdminSecurityService adminSecurityService;
    @Mock
    private AdminAuditService adminAuditService;

    @Test
    void devAdminLoginIssuesAdminToken() {
        AdminAuthService service = service(true);

        Map<String, Object> result = service.login("admin", "admin123456", "127.0.0.1");

        assertEquals(1L, result.get("adminId"));
        assertEquals(true, result.get("devAccount"));
        assertNotNull(result.get("accessToken"));
        assertNotNull(result.get("refreshToken"));
    }

    @Test
    void databaseAdminLoginUsesBcryptAndUpdatesLastLogin() {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);
        AdminAuthService service = service(false);
        AdminUser adminUser = new AdminUser();
        adminUser.setId(7L);
        adminUser.setUsername("ops");
        adminUser.setDisplayName("运营管理员");
        adminUser.setStatus("ACTIVE");
        adminUser.setPasswordHash(passwordEncoder.encode("pass123456"));
        when(adminUserMapper.selectOne(org.mockito.ArgumentMatchers.<Wrapper<AdminUser>>any())).thenReturn(adminUser);

        Map<String, Object> result = service.login("ops", "pass123456", "10.0.0.1");

        assertEquals(7L, result.get("adminId"));
        assertEquals(false, result.get("devAccount"));
        assertFalse(String.valueOf(result.get("accessToken")).isBlank());
        assertNotNull(adminUser.getLastLoginAt());
        assertEquals("10.0.0.1", adminUser.getLastLoginIp());
        verify(adminUserMapper).updateById(adminUser);
    }

    private AdminAuthService service(boolean devBypass) {
        AppProperties properties = new AppProperties(
                new AppProperties.Security(devBypass, 300, 120, 30, SECRET),
                null,
                null
        );
        AuthTokenService tokenService = new AuthTokenService(properties);
        return new AdminAuthService(adminUserMapper, tokenService, new BCryptPasswordEncoder(12), properties, adminSecurityService, adminAuditService);
    }
}
