package com.renjian.liuyingpu.template.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("magic_potions")
public class MagicPotion {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Long templateId;
    private Long templateVersionId;
    private String name;
    private String potionJson;
    private String defaultExportFormat;
    private Integer jpegQuality;
    private String pngOptionsJson;
    private Boolean syncToCloud;
    private Boolean isMemberFeature;
    private String extensionJson;
    private LocalDateTime lastUsedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
