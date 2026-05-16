package com.renjian.liuyingpu.template;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.template.dto.TemplateDtos;
import com.renjian.liuyingpu.template.entity.FrameTemplate;
import com.renjian.liuyingpu.template.entity.FrameTemplateVersion;
import com.renjian.liuyingpu.template.entity.MagicPotion;
import com.renjian.liuyingpu.template.service.PotionService;
import com.renjian.liuyingpu.template.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TemplateController {
    private final TemplateService templateService;
    private final PotionService potionService;

    public TemplateController(TemplateService templateService, PotionService potionService) {
        this.templateService = templateService;
        this.potionService = potionService;
    }

    @GetMapping("/templates/hot")
    public ApiResponse<Page<FrameTemplate>> hot(@RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(templateService.hot(size));
    }

    @GetMapping("/templates")
    public ApiResponse<Page<FrameTemplate>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String category,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(templateService.list(keyword, category, page, size));
    }

    @GetMapping("/templates/{templateId}")
    public ApiResponse<FrameTemplate> detail(@PathVariable Long templateId) {
        return ApiResponse.ok(templateService.detail(templateId));
    }

    @GetMapping("/templates/{templateId}/latest-version")
    public ApiResponse<FrameTemplateVersion> latestVersion(@PathVariable Long templateId) {
        return ApiResponse.ok(templateService.latestVersion(templateId));
    }

    @GetMapping("/templates/favorites")
    public ApiResponse<Page<FrameTemplate>> favorites(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(templateService.favorites(page, size));
    }

    @PostMapping("/templates/{templateId}/favorite")
    public ApiResponse<Map<String, Object>> favorite(@PathVariable Long templateId) {
        templateService.favorite(templateId, true);
        return ApiResponse.ok(Map.of("templateId", templateId, "favorited", true));
    }

    @DeleteMapping("/templates/{templateId}/favorite")
    public ApiResponse<Map<String, Object>> unfavorite(@PathVariable Long templateId) {
        templateService.favorite(templateId, false);
        return ApiResponse.ok(Map.of("templateId", templateId, "favorited", false));
    }

    @GetMapping("/potions")
    public ApiResponse<Page<MagicPotion>> potions(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(potionService.list(page, size));
    }

    @PostMapping("/potions")
    public ApiResponse<MagicPotion> savePotion(@Valid @RequestBody TemplateDtos.PotionSaveRequest request) {
        return ApiResponse.ok(potionService.save(request));
    }
}
