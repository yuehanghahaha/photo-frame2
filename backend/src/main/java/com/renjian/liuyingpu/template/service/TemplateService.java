package com.renjian.liuyingpu.template.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.template.dto.TemplateDtos;
import com.renjian.liuyingpu.template.entity.FrameTemplate;
import com.renjian.liuyingpu.template.entity.FrameTemplateVersion;
import com.renjian.liuyingpu.template.entity.TemplateFavorite;
import com.renjian.liuyingpu.template.mapper.FrameTemplateMapper;
import com.renjian.liuyingpu.template.mapper.FrameTemplateVersionMapper;
import com.renjian.liuyingpu.template.mapper.TemplateFavoriteMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TemplateService {
    private final FrameTemplateMapper templateMapper;
    private final FrameTemplateVersionMapper versionMapper;
    private final TemplateFavoriteMapper favoriteMapper;

    public TemplateService(FrameTemplateMapper templateMapper,
                           FrameTemplateVersionMapper versionMapper,
                           TemplateFavoriteMapper favoriteMapper) {
        this.templateMapper = templateMapper;
        this.versionMapper = versionMapper;
        this.favoriteMapper = favoriteMapper;
    }

    public Page<FrameTemplate> list(String keyword, String categoryCode, int page, int size) {
        LambdaQueryWrapper<FrameTemplate> query = new LambdaQueryWrapper<FrameTemplate>()
                .isNull(FrameTemplate::getDeletedAt)
                .orderByDesc(FrameTemplate::getManualHot)
                .orderByDesc(FrameTemplate::getHotScore)
                .orderByAsc(FrameTemplate::getSortOrder)
                .orderByDesc(FrameTemplate::getUpdatedAt);
        if (keyword != null && !keyword.isBlank()) {
            query.like(FrameTemplate::getName, keyword);
        }
        if (categoryCode != null && !categoryCode.isBlank()) {
            query.eq(FrameTemplate::getCategoryCode, categoryCode);
        }
        return templateMapper.selectPage(Page.of(page, size), query);
    }

    public Page<FrameTemplate> hot(int size) {
        LambdaQueryWrapper<FrameTemplate> query = new LambdaQueryWrapper<FrameTemplate>()
                .isNull(FrameTemplate::getDeletedAt)
                .eq(FrameTemplate::getStatus, "PUBLISHED")
                .orderByDesc(FrameTemplate::getManualHot)
                .orderByDesc(FrameTemplate::getHotScore)
                .last("LIMIT " + Math.max(1, Math.min(size, 50)));
        Page<FrameTemplate> page = Page.of(1, size);
        page.setRecords(templateMapper.selectList(query));
        page.setTotal(page.getRecords().size());
        return page;
    }

    public Page<FrameTemplate> favorites(int page, int size) {
        Long userId = currentUserId();
        Page<TemplateFavorite> favoritePage = favoriteMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<TemplateFavorite>()
                .eq(TemplateFavorite::getUserId, userId)
                .orderByDesc(TemplateFavorite::getCreatedAt));
        List<Long> templateIds = favoritePage.getRecords().stream().map(TemplateFavorite::getTemplateId).toList();
        Page<FrameTemplate> result = Page.of(page, size);
        result.setTotal(favoritePage.getTotal());
        if (templateIds.isEmpty()) {
            result.setRecords(List.of());
            return result;
        }
        result.setRecords(templateMapper.selectList(new LambdaQueryWrapper<FrameTemplate>()
                .in(FrameTemplate::getId, templateIds)
                .isNull(FrameTemplate::getDeletedAt)));
        return result;
    }

    public FrameTemplate detail(Long templateId) {
        FrameTemplate template = templateMapper.selectById(templateId);
        if (template == null || template.getDeletedAt() != null) {
            throw new BizException(ErrorCode.TEMPLATE_NOT_FOUND, Map.of("templateId", templateId));
        }
        return template;
    }

    public FrameTemplateVersion latestVersion(Long templateId) {
        detail(templateId);
        FrameTemplateVersion version = versionMapper.selectOne(new LambdaQueryWrapper<FrameTemplateVersion>()
                .eq(FrameTemplateVersion::getTemplateId, templateId)
                .orderByDesc(FrameTemplateVersion::getVersionNo)
                .last("LIMIT 1"));
        if (version == null) {
            throw new BizException(ErrorCode.TEMPLATE_VERSION_UNAVAILABLE, Map.of("templateId", templateId));
        }
        return version;
    }

    @Transactional
    public FrameTemplate create(TemplateDtos.TemplateCreateRequest request) {
        Long count = templateMapper.selectCount(new LambdaQueryWrapper<FrameTemplate>()
                .eq(FrameTemplate::getCode, request.code()));
        if (count > 0) {
            throw new BizException(ErrorCode.TEMPLATE_DUPLICATED, Map.of("code", request.code()));
        }

        LocalDateTime now = LocalDateTime.now();
        FrameTemplate template = new FrameTemplate();
        template.setCode(request.code());
        template.setName(request.name());
        template.setDescription(request.description());
        template.setCategoryCode(request.categoryCode());
        template.setTagsJson(defaultJson(request.tagsJson(), "[]"));
        template.setCoverUrl(empty(request.coverUrl()));
        template.setPreviewUrl(empty(request.previewUrl()));
        template.setStatus("DRAFT");
        template.setHotMode("AUTO");
        template.setManualHot(Boolean.TRUE.equals(request.manualHot()));
        template.setHotScore(BigDecimal.ZERO);
        template.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        template.setUsageCount(0L);
        template.setExportSuccessCount(0L);
        template.setFavoriteCount(0L);
        template.setViewCount(0L);
        template.setIsMemberOnly(false);
        template.setIsPaid(false);
        template.setCreatedBy(CurrentUserContext.get().adminId());
        template.setUpdatedBy(CurrentUserContext.get().adminId());
        template.setCreatedAt(now);
        template.setUpdatedAt(now);
        template.setVersion(0);
        templateMapper.insert(template);

        FrameTemplateVersion version = createVersion(template.getId(), 1, request.templateJson(), "DRAFT", now);
        versionMapper.insert(version);
        template.setLatestVersionId(version.getId());
        templateMapper.updateById(template);
        return template;
    }

    @Transactional
    public FrameTemplate update(Long templateId, TemplateDtos.TemplateUpdateRequest request) {
        FrameTemplate template = detail(templateId);
        template.setName(request.name());
        template.setDescription(request.description());
        template.setCategoryCode(request.categoryCode());
        template.setTagsJson(defaultJson(request.tagsJson(), "[]"));
        template.setCoverUrl(empty(request.coverUrl()));
        template.setPreviewUrl(empty(request.previewUrl()));
        template.setStatus(request.status() == null || request.status().isBlank() ? template.getStatus() : request.status());
        if (request.manualHot() != null) {
            template.setManualHot(request.manualHot());
        }
        if (request.sortOrder() != null) {
            template.setSortOrder(request.sortOrder());
        }
        if (request.hotMode() != null && !request.hotMode().isBlank()) {
            template.setHotMode(request.hotMode());
        }
        template.setUpdatedBy(CurrentUserContext.get().adminId());
        template.setUpdatedAt(LocalDateTime.now());
        if (request.templateJson() != null && !request.templateJson().isBlank()) {
            int versionNo = Math.toIntExact(versionMapper.selectCount(new LambdaQueryWrapper<FrameTemplateVersion>()
                    .eq(FrameTemplateVersion::getTemplateId, templateId))) + 1;
            FrameTemplateVersion version = createVersion(templateId, versionNo, request.templateJson(), "DRAFT", LocalDateTime.now());
            versionMapper.insert(version);
            template.setLatestVersionId(version.getId());
        }
        templateMapper.updateById(template);
        return template;
    }

    @Transactional
    public FrameTemplate publish(Long templateId) {
        FrameTemplate template = detail(templateId);
        template.setStatus("PUBLISHED");
        template.setUpdatedAt(LocalDateTime.now());
        template.setUpdatedBy(CurrentUserContext.get().adminId());
        templateMapper.updateById(template);
        return template;
    }

    @Transactional
    public FrameTemplate unpublish(Long templateId) {
        FrameTemplate template = detail(templateId);
        template.setStatus("OFFLINE");
        template.setUpdatedAt(LocalDateTime.now());
        template.setUpdatedBy(CurrentUserContext.get().adminId());
        templateMapper.updateById(template);
        return template;
    }

    @Transactional
    public FrameTemplate updateHot(Long templateId, TemplateDtos.TemplateHotRequest request) {
        FrameTemplate template = detail(templateId);
        if (request.manualHot() != null) {
            template.setManualHot(request.manualHot());
        }
        if (request.sortOrder() != null) {
            template.setSortOrder(request.sortOrder());
        }
        if (request.hotMode() != null && !request.hotMode().isBlank()) {
            template.setHotMode(request.hotMode());
        }
        template.setUpdatedBy(CurrentUserContext.get().adminId());
        template.setUpdatedAt(LocalDateTime.now());
        templateMapper.updateById(template);
        return template;
    }

    @Transactional
    public void favorite(Long templateId, boolean favorited) {
        FrameTemplate template = detail(templateId);
        Long userId = currentUserId();
        LambdaQueryWrapper<TemplateFavorite> query = new LambdaQueryWrapper<TemplateFavorite>()
                .eq(TemplateFavorite::getUserId, userId)
                .eq(TemplateFavorite::getTemplateId, templateId);
        TemplateFavorite existing = favoriteMapper.selectOne(query);
        if (favorited && existing == null) {
            TemplateFavorite favorite = new TemplateFavorite();
            favorite.setUserId(userId);
            favorite.setTemplateId(templateId);
            favorite.setCreatedAt(LocalDateTime.now());
            favoriteMapper.insert(favorite);
            template.setFavoriteCount(template.getFavoriteCount() == null ? 1L : template.getFavoriteCount() + 1);
            templateMapper.updateById(template);
        }
        if (!favorited && existing != null) {
            favoriteMapper.deleteById(existing.getId());
            long nextCount = template.getFavoriteCount() == null ? 0L : Math.max(0L, template.getFavoriteCount() - 1);
            template.setFavoriteCount(nextCount);
            templateMapper.updateById(template);
        }
    }

    private FrameTemplateVersion createVersion(Long templateId, int versionNo, String templateJson, String status, LocalDateTime now) {
        FrameTemplateVersion version = new FrameTemplateVersion();
        version.setTemplateId(templateId);
        version.setVersionNo(versionNo);
        version.setSchemaVersion(1);
        version.setTemplateJson(defaultJson(templateJson, defaultTemplateJson()));
        version.setControlsJson("{}");
        version.setCompatibilityJson("{}");
        version.setStatus(status);
        version.setCreatedBy(CurrentUserContext.get().adminId());
        version.setCreatedAt(now);
        return version;
    }

    private String defaultTemplateJson() {
        return "{\"schemaVersion\":1,\"formats\":[\"JPEG\",\"PNG\"],\"defaultFormat\":\"JPEG\",\"jpegQuality\":{\"default\":95,\"min\":70,\"max\":100}}";
    }

    private String defaultJson(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String empty(String value) {
        return value == null ? "" : value;
    }

    private Long currentUserId() {
        Long userId = CurrentUserContext.get().userId();
        return userId == null ? 1000001L : userId;
    }
}
