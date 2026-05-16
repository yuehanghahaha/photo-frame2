package com.renjian.liuyingpu.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("learning_articles")
public class LearningArticle {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long authorUserId;
    private String authorType;
    private Long categoryId;
    private String title;
    private String summary;
    private String coverUrl;
    private String contentFormat;
    private String content;
    private String tagsJson;
    private String difficulty;
    private Integer estimatedMinutes;
    private String status;
    private String reviewStatus;
    private String reviewNote;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private Long viewCount;
    private Long likeCount;
    private Long favoriteCount;
    private Long commentCount;
    private BigDecimal hotScore;
    private Boolean isRecommended;
    private Boolean isMemberOnly;
    private Boolean isPaid;
    private BigDecimal priceAmount;
    private String priceCurrency;
    private LocalDateTime publishedAt;
    private String extensionJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Integer version;
}
