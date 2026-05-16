package com.renjian.liuyingpu.auth;

import com.renjian.liuyingpu.auth.service.AuthService;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.common.CurrentUserContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/sms/send")
    public ApiResponse<Map<String, Object>> sendSms(@Valid @RequestBody SendSmsRequest request) {
        return ApiResponse.ok(authService.sendSms(request.phone()));
    }

    @PostMapping("/sms/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody SmsLoginRequest request) {
        return ApiResponse.ok(authService.login(request.phone(), request.code()));
    }

    @PostMapping("/token/refresh")
    public ApiResponse<Map<String, Object>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ApiResponse<Map<String, Object>> logout() {
        return ApiResponse.ok(Map.of("loggedOut", true));
    }

    @GetMapping("/session")
    public ApiResponse<Map<String, Object>> session(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("authenticated", CurrentUserContext.get().userId() != null);
        data.put("userId", CurrentUserContext.get().userId());
        data.put("devBypass", CurrentUserContext.get().devBypass());
        return ApiResponse.ok(data);
    }

    public record SendSmsRequest(
            @NotBlank
            @Pattern(regexp = "^1\\d{10}$", message = "手机号格式错误")
            String phone
    ) {
    }

    public record SmsLoginRequest(
            @NotBlank
            @Pattern(regexp = "^1\\d{10}$", message = "手机号格式错误")
            String phone,
            @NotBlank
            String code
    ) {
    }

    public record RefreshTokenRequest(@NotBlank String refreshToken) {
    }
}
