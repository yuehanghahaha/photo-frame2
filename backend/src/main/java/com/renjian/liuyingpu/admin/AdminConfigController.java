package com.renjian.liuyingpu.admin;

import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.config.entity.AppConfig;
import com.renjian.liuyingpu.config.service.AppConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1/system-config")
public class AdminConfigController {
    private final AppConfigService appConfigService;

    public AdminConfigController(AppConfigService appConfigService) {
        this.appConfigService = appConfigService;
    }

    @GetMapping
    public ApiResponse<List<AppConfig>> list() {
        return ApiResponse.ok(appConfigService.listAll());
    }

    @PutMapping("/{configKey}")
    public ApiResponse<AppConfig> update(@PathVariable String configKey, @RequestBody ConfigUpdateRequest request) {
        return ApiResponse.ok(appConfigService.update(
                configKey,
                request.configValue(),
                request.valueType(),
                request.description(),
                request.visibleToClient()
        ));
    }

    public record ConfigUpdateRequest(
            String configValue,
            String valueType,
            String description,
            Boolean visibleToClient
    ) {
    }
}
