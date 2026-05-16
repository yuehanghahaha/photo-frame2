package com.renjian.liuyingpu.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post_media")
public class PostMedia {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long postId;
    private String mediaType;
    private Integer sortOrder;
    private String url;
    private String thumbnailUrl;
    private String originalUrl;
    private String storageKey;
    private String originalStorageKey;
    private Integer width;
    private Integer height;
    private Integer durationSeconds;
    private Long fileSize;
    private Long originalFileSize;
    private String contentType;
    private String checksum;
    private String exifJson;
    private String moderationStatus;
    private String extensionJson;
    private LocalDateTime createdAt;
}
