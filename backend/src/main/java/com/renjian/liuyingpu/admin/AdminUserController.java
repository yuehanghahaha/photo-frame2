package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.community.dto.CommunityDtos;
import com.renjian.liuyingpu.user.entity.User;
import com.renjian.liuyingpu.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<Page<User>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(userService.adminList(keyword, status, page, size));
    }

    @PutMapping("/{userId}/status")
    public ApiResponse<User> status(@PathVariable Long userId,
                                    @Valid @RequestBody CommunityDtos.UpdateStatusRequest request) {
        return ApiResponse.ok(userService.updateStatus(userId, request.status()));
    }
}
