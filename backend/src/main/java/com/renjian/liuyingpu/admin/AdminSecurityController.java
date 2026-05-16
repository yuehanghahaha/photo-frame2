package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.admin.dto.AdminSecurityDtos;
import com.renjian.liuyingpu.admin.entity.AdminAuditLog;
import com.renjian.liuyingpu.admin.entity.AdminRole;
import com.renjian.liuyingpu.admin.entity.AdminUser;
import com.renjian.liuyingpu.admin.service.AdminAuditService;
import com.renjian.liuyingpu.admin.service.AdminSecurityService;
import com.renjian.liuyingpu.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/v1/security")
public class AdminSecurityController {
    private final AdminSecurityService adminSecurityService;
    private final AdminAuditService adminAuditService;

    public AdminSecurityController(AdminSecurityService adminSecurityService, AdminAuditService adminAuditService) {
        this.adminSecurityService = adminSecurityService;
        this.adminAuditService = adminAuditService;
    }

    @GetMapping("/permissions")
    public ApiResponse<Map<String, Object>> permissions() {
        return ApiResponse.ok(Map.of(
                "allPermissions", adminSecurityService.allPermissions(),
                "currentPermissions", adminSecurityService.currentPermissions()
        ));
    }

    @GetMapping("/roles")
    public ApiResponse<List<AdminRole>> roles() {
        return ApiResponse.ok(adminSecurityService.roles());
    }

    @PostMapping("/roles")
    public ApiResponse<AdminRole> createRole(@Valid @RequestBody AdminSecurityDtos.RoleRequest request) {
        return ApiResponse.ok(adminSecurityService.createRole(request));
    }

    @PutMapping("/roles/{roleId}")
    public ApiResponse<AdminRole> updateRole(@PathVariable Long roleId,
                                             @Valid @RequestBody AdminSecurityDtos.RoleRequest request) {
        return ApiResponse.ok(adminSecurityService.updateRole(roleId, request));
    }

    @GetMapping("/admins")
    public ApiResponse<Page<AdminUser>> admins(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminSecurityService.admins(keyword, status, page, size));
    }

    @GetMapping("/admins/{adminId}/roles")
    public ApiResponse<List<AdminRole>> adminRoles(@PathVariable Long adminId) {
        return ApiResponse.ok(adminSecurityService.rolesOf(adminId));
    }

    @PutMapping("/admins/{adminId}/roles")
    public ApiResponse<List<AdminRole>> assignRoles(@PathVariable Long adminId,
                                                    @Valid @RequestBody AdminSecurityDtos.AssignRolesRequest request) {
        return ApiResponse.ok(adminSecurityService.assignRoles(adminId, request.roleIds()));
    }

    @GetMapping("/audit-logs")
    public ApiResponse<Page<AdminAuditLog>> auditLogs(@RequestParam(required = false) Long adminId,
                                                      @RequestParam(required = false) String action,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(adminAuditService.list(adminId, action, page, size));
    }
}
