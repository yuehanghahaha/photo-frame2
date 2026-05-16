package com.renjian.liuyingpu.bootstrap;

import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class BootstrapController {
    private final AppProperties appProperties;

    public BootstrapController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping("/bootstrap")
    public ApiResponse<Map<String, Object>> bootstrap() {
        return ApiResponse.ok(Map.of(
                "appName", "人间留影铺",
                "features", Map.of(
                        "batchLimit", appProperties.feature().batchLimit(),
                        "communityImageLimitMb", appProperties.feature().communityImageLimitMb(),
                        "communityImageCountLimit", appProperties.feature().communityImageCountLimit(),
                        "communityVideoDurationSeconds", appProperties.feature().communityVideoDurationSeconds(),
                        "defaultJpegQuality", appProperties.feature().defaultJpegQuality(),
                        "supportedInputFormats", List.of("JPEG", "PNG"),
                        "supportedOutputFormats", List.of("JPEG", "PNG")
                ),
                "tabs", List.of("留影", "社区", "互学", "我的")
        ));
    }
}
