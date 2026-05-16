package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.template.dto.TemplateDtos;
import com.renjian.liuyingpu.template.entity.FrameTemplate;
import com.renjian.liuyingpu.template.entity.FrameTemplateVersion;
import com.renjian.liuyingpu.template.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/templates")
public class AdminTemplateController {
    private final TemplateService templateService;

    public AdminTemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping
    public ApiResponse<Page<FrameTemplate>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String category,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(templateService.list(keyword, category, page, size));
    }

    @PostMapping
    public ApiResponse<FrameTemplate> create(@Valid @RequestBody TemplateDtos.TemplateCreateRequest request) {
        return ApiResponse.ok(templateService.create(request));
    }

    @GetMapping("/{templateId}/latest-version")
    public ApiResponse<FrameTemplateVersion> latestVersion(@PathVariable Long templateId) {
        return ApiResponse.ok(templateService.latestVersion(templateId));
    }

    @PutMapping("/{templateId}")
    public ApiResponse<FrameTemplate> update(@PathVariable Long templateId,
                                             @Valid @RequestBody TemplateDtos.TemplateUpdateRequest request) {
        return ApiResponse.ok(templateService.update(templateId, request));
    }

    @PostMapping("/{templateId}/publish")
    public ApiResponse<FrameTemplate> publish(@PathVariable Long templateId) {
        return ApiResponse.ok(templateService.publish(templateId));
    }

    @PostMapping("/{templateId}/unpublish")
    public ApiResponse<FrameTemplate> unpublish(@PathVariable Long templateId) {
        return ApiResponse.ok(templateService.unpublish(templateId));
    }

    @PutMapping("/{templateId}/hot")
    public ApiResponse<FrameTemplate> hot(@PathVariable Long templateId,
                                          @Valid @RequestBody TemplateDtos.TemplateHotRequest request) {
        return ApiResponse.ok(templateService.updateHot(templateId, request));
    }
}
