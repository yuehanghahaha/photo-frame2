package com.renjian.liuyingpu.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("follows")
public class Follow {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long followerId;
    private Long followeeId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
