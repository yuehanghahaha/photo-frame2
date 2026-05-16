package com.renjian.liuyingpu.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("admin_audit_logs")
public class AdminAuditLog {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long adminId;
    private String action;
    private String targetType;
    private Long targetId;
    private String requestId;
    private String ip;
    private String userAgent;
    private String beforeJson;
    private String afterJson;
    private LocalDateTime createdAt;
}
