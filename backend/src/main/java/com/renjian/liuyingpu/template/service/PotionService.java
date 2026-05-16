package com.renjian.liuyingpu.template.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.template.dto.TemplateDtos;
import com.renjian.liuyingpu.template.entity.MagicPotion;
import com.renjian.liuyingpu.template.mapper.MagicPotionMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PotionService {
    private final MagicPotionMapper potionMapper;

    public PotionService(MagicPotionMapper potionMapper) {
        this.potionMapper = potionMapper;
    }

    public Page<MagicPotion> list(int page, int size) {
        Long userId = currentUserId();
        return potionMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<MagicPotion>()
                .eq(MagicPotion::getUserId, userId)
                .isNull(MagicPotion::getDeletedAt)
                .orderByDesc(MagicPotion::getUpdatedAt));
    }

    public MagicPotion save(TemplateDtos.PotionSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        MagicPotion potion = new MagicPotion();
        potion.setUserId(currentUserId());
        potion.setTemplateId(request.templateId());
        potion.setTemplateVersionId(request.templateVersionId());
        potion.setName(request.name());
        potion.setPotionJson(request.potionJson());
        potion.setDefaultExportFormat(request.defaultExportFormat() == null ? "JPEG" : request.defaultExportFormat());
        potion.setJpegQuality(request.jpegQuality() == null ? 95 : request.jpegQuality());
        potion.setPngOptionsJson(request.pngOptionsJson() == null ? "{}" : request.pngOptionsJson());
        potion.setSyncToCloud(false);
        potion.setIsMemberFeature(false);
        potion.setExtensionJson("{}");
        potion.setLastUsedAt(now);
        potion.setCreatedAt(now);
        potion.setUpdatedAt(now);
        potionMapper.insert(potion);
        return potion;
    }

    private Long currentUserId() {
        Long userId = CurrentUserContext.get().userId();
        return userId == null ? 1000001L : userId;
    }
}
