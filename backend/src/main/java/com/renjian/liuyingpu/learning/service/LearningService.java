package com.renjian.liuyingpu.learning.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.CurrentUserContext;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.community.entity.Interaction;
import com.renjian.liuyingpu.community.mapper.InteractionMapper;
import com.renjian.liuyingpu.learning.dto.LearningDtos;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.entity.LearningCategory;
import com.renjian.liuyingpu.learning.mapper.LearningArticleMapper;
import com.renjian.liuyingpu.learning.mapper.LearningCategoryMapper;
import com.renjian.liuyingpu.moderation.ContentSafetyService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class LearningService {
    private final LearningCategoryMapper categoryMapper;
    private final LearningArticleMapper articleMapper;
    private final InteractionMapper interactionMapper;
    private final ContentSafetyService contentSafetyService;

    public LearningService(LearningCategoryMapper categoryMapper,
                           LearningArticleMapper articleMapper,
                           InteractionMapper interactionMapper,
                           ContentSafetyService contentSafetyService) {
        this.categoryMapper = categoryMapper;
        this.articleMapper = articleMapper;
        this.interactionMapper = interactionMapper;
        this.contentSafetyService = contentSafetyService;
    }

    public List<LearningCategory> categories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<LearningCategory>()
                .eq(LearningCategory::getStatus, "ENABLED")
                .orderByAsc(LearningCategory::getSortOrder));
    }

    public Page<LearningArticle> articles(String categoryCode, int page, int size) {
        LambdaQueryWrapper<LearningArticle> query = new LambdaQueryWrapper<LearningArticle>()
                .eq(LearningArticle::getStatus, "PUBLISHED")
                .isNull(LearningArticle::getDeletedAt)
                .orderByDesc(LearningArticle::getIsRecommended)
                .orderByDesc(LearningArticle::getHotScore)
                .orderByDesc(LearningArticle::getPublishedAt);
        if (categoryCode != null && !categoryCode.isBlank()) {
            LearningCategory category = categoryByCode(categoryCode);
            query.eq(LearningArticle::getCategoryId, category.getId());
        }
        return articleMapper.selectPage(Page.of(page, size), query);
    }

    public Page<LearningArticle> hot(int page, int size) {
        return articleMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<LearningArticle>()
                .eq(LearningArticle::getStatus, "PUBLISHED")
                .isNull(LearningArticle::getDeletedAt)
                .orderByDesc(LearningArticle::getHotScore)
                .orderByDesc(LearningArticle::getViewCount)
                .orderByDesc(LearningArticle::getPublishedAt));
    }

    public Page<LearningArticle> userArticles(Long userId, int page, int size) {
        return articleMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<LearningArticle>()
                .eq(LearningArticle::getAuthorUserId, userId)
                .eq(LearningArticle::getStatus, "PUBLISHED")
                .isNull(LearningArticle::getDeletedAt)
                .orderByDesc(LearningArticle::getPublishedAt));
    }

    public Page<LearningArticle> myInteractedArticles(String actionType, int page, int size) {
        Long userId = CurrentUserContext.get().userId() == null ? 1000001L : CurrentUserContext.get().userId();
        Page<Interaction> interactionPage = interactionMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<Interaction>()
                .eq(Interaction::getUserId, userId)
                .eq(Interaction::getTargetType, "LEARNING_ARTICLE")
                .eq(Interaction::getActionType, actionType)
                .orderByDesc(Interaction::getCreatedAt));
        List<Long> articleIds = interactionPage.getRecords().stream().map(Interaction::getTargetId).toList();
        Page<LearningArticle> result = Page.of(page, size);
        result.setTotal(interactionPage.getTotal());
        if (articleIds.isEmpty()) {
            result.setRecords(List.of());
            return result;
        }
        result.setRecords(articleMapper.selectList(new LambdaQueryWrapper<LearningArticle>()
                .in(LearningArticle::getId, articleIds)
                .isNull(LearningArticle::getDeletedAt)));
        return result;
    }

    public Page<LearningArticle> adminArticles(String status, String reviewStatus, int page, int size) {
        LambdaQueryWrapper<LearningArticle> query = new LambdaQueryWrapper<LearningArticle>()
                .isNull(LearningArticle::getDeletedAt)
                .orderByDesc(LearningArticle::getUpdatedAt);
        if (status != null && !status.isBlank()) {
            query.eq(LearningArticle::getStatus, status);
        }
        if (reviewStatus != null && !reviewStatus.isBlank()) {
            query.eq(LearningArticle::getReviewStatus, reviewStatus);
        }
        return articleMapper.selectPage(Page.of(page, size), query);
    }

    public LearningArticle detail(Long articleId) {
        LearningArticle article = articleOrThrow(articleId);
        article.setViewCount(article.getViewCount() == null ? 1L : article.getViewCount() + 1);
        article.setHotScore(article.getHotScore() == null ? BigDecimal.ONE : article.getHotScore().add(BigDecimal.ONE));
        articleMapper.updateById(article);
        return article;
    }

    @Transactional
    public Map<String, Object> interactArticle(Long articleId, String actionType, boolean enabled) {
        LearningArticle article = articleOrThrow(articleId);
        String normalizedAction = normalizeAction(actionType);
        Long userId = CurrentUserContext.get().userId() == null ? 1000001L : CurrentUserContext.get().userId();
        LambdaQueryWrapper<Interaction> query = new LambdaQueryWrapper<Interaction>()
                .eq(Interaction::getUserId, userId)
                .eq(Interaction::getTargetType, "LEARNING_ARTICLE")
                .eq(Interaction::getTargetId, articleId)
                .eq(Interaction::getActionType, normalizedAction);
        Interaction existing = interactionMapper.selectOne(query);
        boolean changed = false;
        if (enabled && existing == null) {
            Interaction interaction = new Interaction();
            interaction.setUserId(userId);
            interaction.setTargetType("LEARNING_ARTICLE");
            interaction.setTargetId(articleId);
            interaction.setActionType(normalizedAction);
            interaction.setCreatedAt(LocalDateTime.now());
            try {
                interactionMapper.insert(interaction);
                changed = true;
                bumpArticleCounter(article, normalizedAction, 1L);
            } catch (DuplicateKeyException ignored) {
                // Idempotent interaction endpoint: a repeated tap should not fail the client.
            }
        }
        if (!enabled && existing != null) {
            interactionMapper.deleteById(existing.getId());
            changed = true;
            bumpArticleCounter(article, normalizedAction, -1L);
        }
        return Map.of(
                "articleId", articleId,
                "actionType", normalizedAction,
                "enabled", enabled,
                "changed", changed,
                "likeCount", article.getLikeCount() == null ? 0L : article.getLikeCount(),
                "favoriteCount", article.getFavoriteCount() == null ? 0L : article.getFavoriteCount()
        );
    }

    @Transactional
    public LearningCategory createCategory(LearningDtos.CategoryRequest request) {
        LocalDateTime now = LocalDateTime.now();
        LearningCategory category = new LearningCategory();
        category.setCode(request.code());
        category.setName(request.name());
        category.setParentId(request.parentId());
        category.setIconUrl(empty(request.iconUrl()));
        category.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        category.setStatus(defaultText(request.status(), "ENABLED"));
        category.setCreatedAt(now);
        category.setUpdatedAt(now);
        categoryMapper.insert(category);
        return category;
    }

    @Transactional
    public LearningArticle createArticle(LearningDtos.ArticleRequest request) {
        ensureCategory(request.categoryId());
        ensureArticleContentSafe(request);
        LocalDateTime now = LocalDateTime.now();
        LearningArticle article = new LearningArticle();
        article.setAuthorUserId(request.authorUserId());
        article.setAuthorType(defaultText(request.authorType(), "ADMIN"));
        article.setCategoryId(request.categoryId());
        article.setTitle(request.title());
        article.setSummary(request.summary());
        article.setCoverUrl(empty(request.coverUrl()));
        article.setContentFormat(defaultText(request.contentFormat(), "MARKDOWN"));
        article.setContent(request.content());
        article.setTagsJson(defaultText(request.tagsJson(), "[]"));
        article.setDifficulty(request.difficulty());
        article.setEstimatedMinutes(request.estimatedMinutes());
        article.setStatus(defaultText(request.status(), "PUBLISHED"));
        article.setReviewStatus(defaultText(request.reviewStatus(), "APPROVED"));
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(0L);
        article.setHotScore(BigDecimal.ZERO);
        article.setIsRecommended(Boolean.TRUE.equals(request.isRecommended()));
        article.setIsMemberOnly(Boolean.TRUE.equals(request.isMemberOnly()));
        article.setIsPaid(Boolean.TRUE.equals(request.isPaid()));
        article.setPublishedAt("PUBLISHED".equals(article.getStatus()) ? now : null);
        article.setExtensionJson("{}");
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        article.setVersion(0);
        articleMapper.insert(article);
        return article;
    }

    @Transactional
    public LearningArticle submitArticle(LearningDtos.ArticleRequest request) {
        ensureCategory(request.categoryId());
        ensureArticleContentSafe(request);
        LocalDateTime now = LocalDateTime.now();
        LearningArticle article = new LearningArticle();
        article.setAuthorUserId(CurrentUserContext.get().userId() == null ? 1000001L : CurrentUserContext.get().userId());
        article.setAuthorType("ELITE_USER");
        article.setCategoryId(request.categoryId());
        article.setTitle(request.title());
        article.setSummary(request.summary());
        article.setCoverUrl(empty(request.coverUrl()));
        article.setContentFormat(defaultText(request.contentFormat(), "MARKDOWN"));
        article.setContent(request.content());
        article.setTagsJson(defaultText(request.tagsJson(), "[]"));
        article.setDifficulty(request.difficulty());
        article.setEstimatedMinutes(request.estimatedMinutes());
        article.setStatus("DRAFT");
        article.setReviewStatus("PENDING");
        article.setViewCount(0L);
        article.setLikeCount(0L);
        article.setFavoriteCount(0L);
        article.setCommentCount(0L);
        article.setHotScore(BigDecimal.ZERO);
        article.setIsRecommended(false);
        article.setIsMemberOnly(Boolean.TRUE.equals(request.isMemberOnly()));
        article.setIsPaid(Boolean.TRUE.equals(request.isPaid()));
        article.setExtensionJson("{}");
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        article.setVersion(0);
        articleMapper.insert(article);
        return article;
    }

    @Transactional
    public LearningArticle updateArticle(Long articleId, LearningDtos.ArticleRequest request) {
        ensureCategory(request.categoryId());
        ensureArticleContentSafe(request);
        LearningArticle article = articleOrThrow(articleId);
        article.setAuthorUserId(request.authorUserId());
        article.setAuthorType(defaultText(request.authorType(), article.getAuthorType()));
        article.setCategoryId(request.categoryId());
        article.setTitle(request.title());
        article.setSummary(request.summary());
        article.setCoverUrl(empty(request.coverUrl()));
        article.setContentFormat(defaultText(request.contentFormat(), article.getContentFormat()));
        article.setContent(request.content());
        article.setTagsJson(defaultText(request.tagsJson(), "[]"));
        article.setDifficulty(request.difficulty());
        article.setEstimatedMinutes(request.estimatedMinutes());
        article.setStatus(defaultText(request.status(), article.getStatus()));
        article.setReviewStatus(defaultText(request.reviewStatus(), article.getReviewStatus()));
        article.setIsRecommended(Boolean.TRUE.equals(request.isRecommended()));
        article.setIsMemberOnly(Boolean.TRUE.equals(request.isMemberOnly()));
        article.setIsPaid(Boolean.TRUE.equals(request.isPaid()));
        if ("PUBLISHED".equals(article.getStatus()) && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        article.setUpdatedAt(LocalDateTime.now());
        articleMapper.updateById(article);
        return article;
    }

    @Transactional
    public LearningArticle review(Long articleId, LearningDtos.ReviewRequest request) {
        LearningArticle article = articleOrThrow(articleId);
        article.setReviewStatus(defaultText(request.reviewStatus(), "APPROVED"));
        article.setReviewNote(request.reviewNote());
        article.setReviewedBy(CurrentUserContext.get().adminId());
        article.setReviewedAt(LocalDateTime.now());
        if (request.status() != null && !request.status().isBlank()) {
            article.setStatus(request.status());
            if ("PUBLISHED".equals(request.status()) && article.getPublishedAt() == null) {
                article.setPublishedAt(LocalDateTime.now());
            }
        }
        article.setUpdatedAt(LocalDateTime.now());
        articleMapper.updateById(article);
        return article;
    }

    private LearningCategory categoryByCode(String categoryCode) {
        LearningCategory category = categoryMapper.selectOne(new LambdaQueryWrapper<LearningCategory>()
                .eq(LearningCategory::getCode, categoryCode)
                .last("LIMIT 1"));
        if (category == null) {
            throw new BizException(ErrorCode.LEARNING_CATEGORY_NOT_FOUND, Map.of("categoryCode", categoryCode));
        }
        return category;
    }

    private void ensureCategory(Long categoryId) {
        LearningCategory category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(ErrorCode.LEARNING_CATEGORY_NOT_FOUND, Map.of("categoryId", categoryId));
        }
    }

    private LearningArticle articleOrThrow(Long articleId) {
        LearningArticle article = articleMapper.selectById(articleId);
        if (article == null || article.getDeletedAt() != null) {
            throw new BizException(ErrorCode.LEARNING_NOT_FOUND, Map.of("articleId", articleId));
        }
        return article;
    }

    private String normalizeAction(String value) {
        String actionType = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        if (!"LIKE".equals(actionType) && !"FAVORITE".equals(actionType)) {
            throw new BizException(ErrorCode.SYS_BAD_REQUEST, Map.of("actionType", value == null ? "" : value));
        }
        return actionType;
    }

    private void bumpArticleCounter(LearningArticle article, String actionType, long delta) {
        if ("LIKE".equals(actionType)) {
            long next = Math.max(0L, (article.getLikeCount() == null ? 0L : article.getLikeCount()) + delta);
            article.setLikeCount(next);
        }
        if ("FAVORITE".equals(actionType)) {
            long next = Math.max(0L, (article.getFavoriteCount() == null ? 0L : article.getFavoriteCount()) + delta);
            article.setFavoriteCount(next);
        }
        article.setHotScore((article.getHotScore() == null ? BigDecimal.ZERO : article.getHotScore()).add(BigDecimal.valueOf(delta > 0 ? 2L : -2L)));
        article.setUpdatedAt(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    private void ensureArticleContentSafe(LearningDtos.ArticleRequest request) {
        contentSafetyService.ensureTextSafe("learning_title", request.title());
        contentSafetyService.ensureTextSafe("learning_summary", request.summary());
        contentSafetyService.ensureTextSafe("learning_content", request.content());
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String empty(String value) {
        return value == null ? "" : value;
    }
}
