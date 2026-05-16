package com.renjian.liuyingpu.template.dto;

import jakarta.validation.constraints.NotBlank;

public final class TemplateDtos {
    private TemplateDtos() {
    }

    public record TemplateCreateRequest(
            @NotBlank String code,
            @NotBlank String name,
            @NotBlank String categoryCode,
            String description,
            String coverUrl,
            String previewUrl,
            String tagsJson,
            String templateJson,
            Boolean manualHot,
            Integer sortOrder
    ) {
    }

    public record TemplateUpdateRequest(
            @NotBlank String name,
            @NotBlank String categoryCode,
            String description,
            String coverUrl,
            String previewUrl,
            String tagsJson,
            String templateJson,
            String status,
            Boolean manualHot,
            Integer sortOrder,
            String hotMode
    ) {
    }

    public record TemplateHotRequest(
            Boolean manualHot,
            Integer sortOrder,
            String hotMode
    ) {
    }

    public record PotionSaveRequest(
            Long templateId,
            Long templateVersionId,
            @NotBlank String name,
            @NotBlank String potionJson,
            String defaultExportFormat,
            Integer jpegQuality,
            String pngOptionsJson
    ) {
    }
}
