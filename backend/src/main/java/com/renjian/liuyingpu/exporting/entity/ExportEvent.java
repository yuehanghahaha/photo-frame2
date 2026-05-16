package com.renjian.liuyingpu.exporting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("export_events")
public class ExportEvent {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long templateId;
    private Long templateVersionId;
    private Long potionId;
    private String inputFormat;
    private Long inputFileSize;
    private Integer inputWidth;
    private Integer inputHeight;
    private String outputFormat;
    private Integer jpegQuality;
    private Long outputFileSize;
    private Integer outputWidth;
    private Integer outputHeight;
    private Integer batchSize;
    private Integer batchIndex;
    private Boolean success;
    private String errorCode;
    private Long durationMs;
    private Boolean safeMode;
    private String appVersion;
    private String deviceModel;
    private String extensionJson;
    private LocalDateTime createdAt;
}
