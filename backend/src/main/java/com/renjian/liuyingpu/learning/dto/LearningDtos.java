package com.renjian.liuyingpu.learning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class LearningDtos {
    private LearningDtos() {
    }

    public record CategoryRequest(
            @NotBlank String code,
            @NotBlank String name,
            Long parentId,
            String iconUrl,
            Integer sortOrder,
            String status
    ) {
    }

    public record ArticleRequest(
            Long authorUserId,
            String authorType,
            @NotNull Long categoryId,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 500) String summary,
            String coverUrl,
            String contentFormat,
            @NotBlank String content,
            String tagsJson,
            String difficulty,
            Integer estimatedMinutes,
            String status,
            String reviewStatus,
            Boolean isRecommended,
            Boolean isMemberOnly,
            Boolean isPaid
    ) {
    }

    public record ReviewRequest(
            String reviewStatus,
            String reviewNote,
            String status
    ) {
    }
}
