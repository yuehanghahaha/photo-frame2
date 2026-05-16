package com.renjian.liuyingpu.exporting.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class ExportDtos {
    private ExportDtos() {
    }

    public record ExportEventRequest(
            Long templateId,
            Long templateVersionId,
            Long potionId,
            @NotBlank String inputFormat,
            Long inputFileSize,
            Integer inputWidth,
            Integer inputHeight,
            @NotBlank String outputFormat,
            @Min(70) @Max(100) Integer jpegQuality,
            Long outputFileSize,
            Integer outputWidth,
            Integer outputHeight,
            @NotNull @Min(1) @Max(10) Integer batchSize,
            @NotNull @Min(1) @Max(10) Integer batchIndex,
            @NotNull Boolean success,
            String errorCode,
            Long durationMs,
            Boolean safeMode,
            String appVersion,
            String deviceModel,
            String extensionJson
    ) {
    }

    public record BatchExportEventRequest(
            @NotNull @Min(1) @Max(10) Integer batchSize,
            @NotNull List<ExportEventRequest> events
    ) {
    }
}
