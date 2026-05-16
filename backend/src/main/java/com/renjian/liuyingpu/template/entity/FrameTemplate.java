package com.renjian.liuyingpu.template.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("frame_templates")
public class FrameTemplate {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String code;
    private String name;
    private String description;
    private Long categoryId;
    private String categoryCode;
    private String tagsJson;
    private String coverUrl;
    private String previewUrl;
    private String status;
    private Long latestVersionId;
    private String hotMode;
    private Boolean manualHot;
    private BigDecimal hotScore;
    private Integer sortOrder;
    private Long usageCount;
    private Long exportSuccessCount;
    private Long favoriteCount;
    private Long viewCount;
    private Boolean isMemberOnly;
    private Boolean isPaid;
    private BigDecimal priceAmount;
    private String priceCurrency;
    private Long creatorUserId;
    private String revenueShareJson;
    private String extensionJson;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private Integer version;
}
