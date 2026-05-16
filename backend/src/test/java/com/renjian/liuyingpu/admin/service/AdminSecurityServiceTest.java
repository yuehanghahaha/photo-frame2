package com.renjian.liuyingpu.admin.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.admin.entity.AdminRole;
import com.renjian.liuyingpu.admin.entity.AdminUserRole;
import com.renjian.liuyingpu.admin.mapper.AdminRoleMapper;
import com.renjian.liuyingpu.admin.mapper.AdminUserMapper;
import com.renjian.liuyingpu.admin.mapper.AdminUserRoleMapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.CurrentUserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminSecurityServiceTest {
    @Mock
    private AdminUserMapper adminUserMapper;
    @Mock
    private AdminRoleMapper adminRoleMapper;
    @Mock
    private AdminUserRoleMapper adminUserRoleMapper;

    @AfterEach
    void tearDown() {
        CurrentUserContext.clear();
    }

    @Test
    void devBypassGetsAllPermissions() {
        CurrentUserContext.set(new CurrentUser(null, 1L, true));
        AdminSecurityService service = service();

        Set<String> permissions = service.currentPermissions();

        assertTrue(permissions.contains(AdminSecurityService.SUPER_PERMISSION));
        assertDoesNotThrow(() -> service.assertAllowed(request("POST", "/api/admin/v1/templates")));
    }

    @Test
    void viewerCannotWriteTemplate() {
        CurrentUserContext.set(new CurrentUser(null, 8L, false));
        AdminSecurityService service = service();
        AdminUserRole userRole = new AdminUserRole();
        userRole.setRoleId(9000003L);
        AdminRole role = new AdminRole();
        role.setCode("viewer");
        role.setStatus("ACTIVE");
        role.setPermissionsJson("[\"templates:read\"]");
        when(adminUserRoleMapper.selectList(org.mockito.ArgumentMatchers.<Wrapper<AdminUserRole>>any())).thenReturn(List.of(userRole));
        when(adminRoleMapper.selectByIds(org.mockito.ArgumentMatchers.<Collection<? extends Serializable>>any())).thenReturn(List.of(role));

        assertThrows(BizException.class, () -> service.assertAllowed(request("POST", "/api/admin/v1/templates")));
    }

    private AdminSecurityService service() {
        return new AdminSecurityService(adminUserMapper, adminRoleMapper, adminUserRoleMapper, new ObjectMapper());
    }

    private MockHttpServletRequest request(String method, String path) {
        return new MockHttpServletRequest(method, path);
    }
}
