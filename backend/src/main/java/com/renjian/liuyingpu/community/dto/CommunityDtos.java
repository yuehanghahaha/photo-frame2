package com.renjian.liuyingpu.community.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class CommunityDtos {
    private CommunityDtos() {
    }

    public record MediaRequest(
            @NotBlank String mediaType,
            @NotBlank String url,
            String thumbnailUrl,
            String originalUrl,
            String storageKey,
            String originalStorageKey,
            Integer width,
            Integer height,
            Integer durationSeconds,
            @NotNull Long fileSize,
            Long originalFileSize,
            @NotBlank String contentType,
            String checksum,
            String exifJson
    ) {
    }

    public record CreatePostRequest(
            @Size(max = 2000) String content,
            String postType,
            String feedVisibility,
            String locationName,
            Long templateId,
            Boolean allowOriginalDisplay,
            @Valid List<MediaRequest> media
    ) {
    }

    public record CreateCommentRequest(
            Long parentId,
            @NotBlank @Size(max = 1000) String content
    ) {
    }

    public record ReportRequest(
            @NotBlank String targetType,
            @NotNull Long targetId,
            @NotBlank @Size(max = 128) String reason,
            @Size(max = 1000) String description
    ) {
    }

    public record UpdateStatusRequest(
            @NotBlank String status
    ) {
    }

    public record HandleReportRequest(
            String status,
            String handleNote
    ) {
    }
}
