package com.renjian.liuyingpu.template.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("frame_template_versions")
public class FrameTemplateVersion {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long templateId;
    private Integer versionNo;
    private Integer schemaVersion;
    private String templateJson;
    private String controlsJson;
    private String compatibilityJson;
    private String changelog;
    private String status;
    private String minAppVersion;
    private Long createdBy;
    private LocalDateTime createdAt;
}
