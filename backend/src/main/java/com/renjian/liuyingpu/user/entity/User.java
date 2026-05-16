package com.renjian.liuyingpu.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String username;
    private String phone;
    private String email;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String status;
    private String userType;
    private String eliteStatus;
    private String creatorStatus;
    private String membershipLevel;
    private LocalDateTime membershipExpireAt;
    private Long forcePoints;
    private Integer forceLevel;
    private Long followingCount;
    private Long followerCount;
    private Long postCount;
    private Long learningArticleCount;
    private Long customTemplateCount;
    private LocalDateTime lastActiveAt;
    private String settingsJson;
    private String extensionJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Integer version;
}
