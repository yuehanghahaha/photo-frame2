package com.renjian.liuyingpu.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("posts")
public class Post {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private String content;
    private String postType;
    private String feedVisibility;
    private String status;
    private String locationName;
    private Long templateId;
    private Boolean allowOriginalDisplay;
    private Boolean originalUploadMemberOnly;
    private Long likeCount;
    private Long favoriteCount;
    private Long commentCount;
    private Long viewCount;
    private Long reportCount;
    private BigDecimal hotScore;
    private LocalDateTime publishedAt;
    private String extensionJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Integer version;
}
