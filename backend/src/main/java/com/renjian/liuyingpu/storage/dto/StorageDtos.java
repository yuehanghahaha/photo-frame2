package com.renjian.liuyingpu.storage.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.Map;

public final class StorageDtos {
    private StorageDtos() {
    }

    public record PrepareUploadRequest(
            @NotBlank String bizType,
            Long bizId,
            @NotBlank String fileName,
            @NotBlank String contentType,
            @NotNull @Positive Long fileSize,
            Integer width,
            Integer height,
            Integer durationSeconds,
            String checksum
    ) {
    }

    public record PrepareUploadResponse(
            Long fileId,
            String bucketName,
            String objectKey,
            String publicUrl,
            String uploadMode,
            String uploadUrl,
            Map<String, String> headers,
            Map<String, String> formData,
            LocalDateTime expiresAt,
            Map<String, Object> constraints
    ) {
    }

    public record CompleteUploadRequest(
            @NotBlank String status,
            String publicUrl,
            String checksum
    ) {
    }
}
