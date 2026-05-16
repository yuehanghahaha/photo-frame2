package com.renjian.liuyingpu.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("verification_codes")
public class VerificationCode {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String scene;
    private String phone;
    private String codeHash;
    private String status;
    private String sendChannel;
    private String sendIp;
    private String userAgent;
    private LocalDateTime expiresAt;
    private LocalDateTime usedAt;
    private Integer attemptCount;
    private String extensionJson;
    private LocalDateTime createdAt;
}
