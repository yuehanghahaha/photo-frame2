package com.renjian.liuyingpu.storage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("oss_files")
public class OssFile {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long ownerUserId;
    private String bizType;
    private Long bizId;
    private String bucketName;
    private String objectKey;
    private String publicUrl;
    private String contentType;
    private String fileExt;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private Integer durationSeconds;
    private String checksum;
    private String status;
    private String scanStatus;
    private String extensionJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
