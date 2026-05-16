package com.renjian.liuyingpu.config.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("app_config")
public class AppConfig {
    @TableId
    private String configKey;
    private String configValue;
    private String valueType;
    private String description;
    private Boolean visibleToClient;
    private Long updatedBy;
    private LocalDateTime updatedAt;
}
