package com.renjian.liuyingpu.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renjian.liuyingpu.admin.dto.AdminSecurityDtos;
import com.renjian.liuyingpu.admin.entity.AdminRole;
import com.renjian.liuyingpu.admin.entity.AdminUser;
import com.renjian.liuyingpu.admin.entity.AdminUserRole;
import com.renjian.liuyingpu.admin.mapper.AdminRoleMapper;
import com.renjian.liuyingpu.admin.mapper.AdminUserMapper;
import com.renjian.liuyingpu.admin.mapper.AdminUserRoleMapper;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUser;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class AdminSecurityService {
    public static final String SUPER_PERMISSION = "*";

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    private static final List<String> ALL_PERMISSIONS = List.of(
            SUPER_PERMISSION,
            "dashboard:read",
            "statistics:read",
            "templates:read",
            "templates:write",
            "community:read",
            "community:moderate",
            "learning:read",
            "learning:write",
            "learning:review",
            "users:read",
            "users:write",
            "files:read",
            "settings:read",
            "settings:write",
            "security:read",
            "security:write"
    );

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final AdminUserRoleMapper adminUserRoleMapper;
    private final ObjectMapper objectMapper;

    public AdminSecurityService(AdminUserMapper adminUserMapper,
                                AdminRoleMapper adminRoleMapper,
                                AdminUserRoleMapper adminUserRoleMapper,
                                ObjectMapper objectMapper) {
        this.adminUserMapper = adminUserMapper;
        this.adminRoleMapper = adminRoleMapper;
        this.adminUserRoleMapper = adminUserRoleMapper;
        this.objectMapper = objectMapper;
    }

    public List<String> allPermissions() {
        return ALL_PERMISSIONS;
    }

    public Set<String> currentPermissions() {
        CurrentUser currentUser = CurrentUserContext.get();
        if (currentUser.devBypass()) {
            return new LinkedHashSet<>(ALL_PERMISSIONS);
        }
        if (currentUser.adminId() == null) {
            return Set.of();
        }
        return permissionsOf(currentUser.adminId());
    }

    public void assertAllowed(HttpServletRequest request) {
        String permission = requiredPermission(request);
        if (permission == null) {
            return;
        }
        CurrentUser currentUser = CurrentUserContext.get();
        if (currentUser.devBypass()) {
            return;
        }
        Set<String> permissions = currentPermissions();
        if (!hasPermission(permissions, permission)) {
            throw new BizException(ErrorCode.AUTH_ROLE_FORBIDDEN, Map.of("permission", permission));
        }
    }

    public Page<AdminUser> admins(String keyword, String status, int page, int size) {
        return adminUserMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<AdminUser>()
                .and(keyword != null && !keyword.isBlank(), wrapper -> wrapper
                        .like(AdminUser::getUsername, keyword)
                        .or()
                        .like(AdminUser::getDisplayName, keyword))
                .eq(status != null && !status.isBlank(), AdminUser::getStatus, status)
                .isNull(AdminUser::getDeletedAt)
                .orderByDesc(AdminUser::getCreatedAt));
    }

    public List<AdminRole> roles() {
        return adminRoleMapper.selectList(new LambdaQueryWrapper<AdminRole>()
                .orderByAsc(AdminRole::getCode));
    }

    public List<AdminRole> rolesOf(Long adminId) {
        List<Long> roleIds = adminUserRoleMapper.selectList(new LambdaQueryWrapper<AdminUserRole>()
                        .eq(AdminUserRole::getAdminUserId, adminId))
                .stream()
                .map(AdminUserRole::getRoleId)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return adminRoleMapper.selectByIds(roleIds).stream()
                .sorted(Comparator.comparing(AdminRole::getCode))
                .toList();
    }

    @Transactional
    public AdminRole createRole(AdminSecurityDtos.RoleRequest request) {
        AdminRole duplicated = adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>()
                .eq(AdminRole::getCode, request.code())
                .last("LIMIT 1"));
        if (duplicated != null) {
            throw new BizException(ErrorCode.SYS_DUPLICATED, Map.of("code", request.code()));
        }
        AdminRole role = new AdminRole();
        role.setCode(request.code().trim());
        role.setName(request.name().trim());
        role.setDescription(request.description());
        role.setPermissionsJson(toJson(sanitizePermissions(request.permissions())));
        role.setStatus(statusOrActive(request.status()));
        role.setCreatedAt(LocalDateTime.now());
        role.setUpdatedAt(LocalDateTime.now());
        adminRoleMapper.insert(role);
        return role;
    }

    @Transactional
    public AdminRole updateRole(Long roleId, AdminSecurityDtos.RoleRequest request) {
        AdminRole role = adminRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException(ErrorCode.SYS_NOT_FOUND, Map.of("roleId", roleId));
        }
        role.setCode(request.code().trim());
        role.setName(request.name().trim());
        role.setDescription(request.description());
        role.setPermissionsJson(toJson(sanitizePermissions(request.permissions())));
        role.setStatus(statusOrActive(request.status()));
        role.setUpdatedAt(LocalDateTime.now());
        adminRoleMapper.updateById(role);
        return role;
    }

    @Transactional
    public List<AdminRole> assignRoles(Long adminId, List<Long> roleIds) {
        AdminUser adminUser = adminUserMapper.selectById(adminId);
        if (adminUser == null || adminUser.getDeletedAt() != null) {
            throw new BizException(ErrorCode.SYS_NOT_FOUND, Map.of("adminId", adminId));
        }
        List<Long> distinctRoleIds = roleIds == null ? List.of() : roleIds.stream().distinct().toList();
        if (!distinctRoleIds.isEmpty() && adminRoleMapper.selectByIds(distinctRoleIds).size() != distinctRoleIds.size()) {
            throw new BizException(ErrorCode.SYS_BAD_REQUEST, Map.of("roleIds", distinctRoleIds));
        }
        adminUserRoleMapper.delete(new LambdaQueryWrapper<AdminUserRole>()
                .eq(AdminUserRole::getAdminUserId, adminId));
        LocalDateTime now = LocalDateTime.now();
        for (Long roleId : distinctRoleIds) {
            AdminUserRole userRole = new AdminUserRole();
            userRole.setAdminUserId(adminId);
            userRole.setRoleId(roleId);
            userRole.setCreatedAt(now);
            adminUserRoleMapper.insert(userRole);
        }
        return rolesOf(adminId);
    }

    private Set<String> permissionsOf(Long adminId) {
        List<AdminRole> roles = rolesOf(adminId).stream()
                .filter(role -> "ACTIVE".equals(role.getStatus()))
                .toList();
        Set<String> permissions = new LinkedHashSet<>();
        for (AdminRole role : roles) {
            permissions.addAll(parsePermissions(role.getPermissionsJson()));
        }
        return permissions;
    }

    private boolean hasPermission(Set<String> permissions, String required) {
        if (SUPER_PERMISSION.equals(required)) {
            return permissions.contains(SUPER_PERMISSION);
        }
        String domainWildcard = required.substring(0, required.indexOf(':')) + ":*";
        return permissions.contains(SUPER_PERMISSION)
                || permissions.contains(required)
                || permissions.contains(domainWildcard);
    }

    private List<String> parsePermissions(String permissionsJson) {
        if (permissionsJson == null || permissionsJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(permissionsJson, STRING_LIST);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCode.SYS_BAD_REQUEST, Map.of("permissionsJson", permissionsJson));
        }
    }

    private List<String> sanitizePermissions(List<String> permissions) {
        Set<String> sanitized = new LinkedHashSet<>();
        for (String permission : permissions) {
            if (permission != null && !permission.isBlank()) {
                sanitized.add(permission.trim());
            }
        }
        return new ArrayList<>(sanitized);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BizException(ErrorCode.SYS_BAD_REQUEST, Map.of("json", "invalid"));
        }
    }

    private String statusOrActive(String status) {
        if (status == null || status.isBlank()) {
            return "ACTIVE";
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private String requiredPermission(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        if (!path.startsWith("/api/admin/") || path.startsWith("/api/admin/v1/auth/")) {
            return null;
        }
        if (path.startsWith("/api/admin/v1/dashboard")) {
            return "dashboard:read";
        }
        if (path.startsWith("/api/admin/v1/statistics")) {
            return "statistics:read";
        }
        if (path.startsWith("/api/admin/v1/templates")) {
            return readOnly(method) ? "templates:read" : "templates:write";
        }
        if (path.startsWith("/api/admin/v1/community")) {
            return readOnly(method) ? "community:read" : "community:moderate";
        }
        if (path.startsWith("/api/admin/v1/learning")) {
            if (path.contains("/review")) {
                return "learning:review";
            }
            return readOnly(method) ? "learning:read" : "learning:write";
        }
        if (path.startsWith("/api/admin/v1/users")) {
            return readOnly(method) ? "users:read" : "users:write";
        }
        if (path.startsWith("/api/admin/v1/files") || path.startsWith("/api/admin/v1/export-events")) {
            return "files:read";
        }
        if (path.startsWith("/api/admin/v1/system-config")) {
            return readOnly(method) ? "settings:read" : "settings:write";
        }
        if (path.startsWith("/api/admin/v1/security")) {
            return readOnly(method) ? "security:read" : "security:write";
        }
        return SUPER_PERMISSION;
    }

    private boolean readOnly(String method) {
        return "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);
    }
}
