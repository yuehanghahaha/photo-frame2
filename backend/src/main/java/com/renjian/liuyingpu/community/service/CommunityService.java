package com.renjian.liuyingpu.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.BizException;
import com.renjian.liuyingpu.common.ErrorCode;
import com.renjian.liuyingpu.community.dto.CommunityDtos;
import com.renjian.liuyingpu.community.entity.Follow;
import com.renjian.liuyingpu.community.entity.Post;
import com.renjian.liuyingpu.community.entity.PostComment;
import com.renjian.liuyingpu.community.entity.PostMedia;
import com.renjian.liuyingpu.community.entity.Report;
import com.renjian.liuyingpu.community.entity.Interaction;
import com.renjian.liuyingpu.community.mapper.FollowMapper;
import com.renjian.liuyingpu.community.mapper.InteractionMapper;
import com.renjian.liuyingpu.community.mapper.PostCommentMapper;
import com.renjian.liuyingpu.community.mapper.PostMapper;
import com.renjian.liuyingpu.community.mapper.PostMediaMapper;
import com.renjian.liuyingpu.community.mapper.ReportMapper;
import com.renjian.liuyingpu.moderation.ContentSafetyService;
import com.renjian.liuyingpu.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CommunityService {
    private static final long IMAGE_MAX_BYTES = 50L * 1024L * 1024L;
    private static final int IMAGE_MAX_COUNT = 9;
    private static final int VIDEO_MAX_SECONDS = 120;

    private final PostMapper postMapper;
    private final PostMediaMapper mediaMapper;
    private final PostCommentMapper commentMapper;
    private final ReportMapper reportMapper;
    private final InteractionMapper interactionMapper;
    private final FollowMapper followMapper;
    private final UserService userService;
    private final ContentSafetyService contentSafetyService;

    public CommunityService(PostMapper postMapper,
                            PostMediaMapper mediaMapper,
                            PostCommentMapper commentMapper,
                            ReportMapper reportMapper,
                            InteractionMapper interactionMapper,
                            FollowMapper followMapper,
                            UserService userService,
                            ContentSafetyService contentSafetyService) {
        this.postMapper = postMapper;
        this.mediaMapper = mediaMapper;
        this.commentMapper = commentMapper;
        this.reportMapper = reportMapper;
        this.interactionMapper = interactionMapper;
        this.followMapper = followMapper;
        this.userService = userService;
        this.contentSafetyService = contentSafetyService;
    }

    public Page<Post> feed(String stream, int page, int size) {
        LambdaQueryWrapper<Post> query = new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, "PUBLISHED")
                .eq(Post::getFeedVisibility, "PUBLIC")
                .isNull(Post::getDeletedAt);
        if ("following".equals(stream)) {
            List<Long> followeeIds = followMapper.selectList(new LambdaQueryWrapper<Follow>()
                            .eq(Follow::getFollowerId, userService.currentUserId())
                            .eq(Follow::getStatus, "ACTIVE"))
                    .stream()
                    .map(Follow::getFolloweeId)
                    .toList();
            Page<Post> empty = Page.of(page, size);
            if (followeeIds.isEmpty()) {
                empty.setRecords(List.of());
                empty.setTotal(0);
                return empty;
            }
            query.in(Post::getUserId, followeeIds);
        }
        if ("recommend".equals(stream)) {
            query.orderByDesc(Post::getHotScore).orderByDesc(Post::getPublishedAt);
        } else {
            query.orderByDesc(Post::getPublishedAt);
        }
        return postMapper.selectPage(Page.of(page, size), query);
    }

    public Page<Post> userPosts(Long userId, int page, int size) {
        userService.detail(userId);
        return postMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, userId)
                .eq(Post::getStatus, "PUBLISHED")
                .isNull(Post::getDeletedAt)
                .orderByDesc(Post::getPublishedAt));
    }

    public Page<Post> myInteractedPosts(String actionType, int page, int size) {
        Long userId = userService.currentUserId();
        Page<Interaction> interactionPage = interactionMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<Interaction>()
                .eq(Interaction::getUserId, userId)
                .eq(Interaction::getTargetType, "POST")
                .eq(Interaction::getActionType, normalize(actionType))
                .orderByDesc(Interaction::getCreatedAt));
        List<Long> postIds = interactionPage.getRecords().stream().map(Interaction::getTargetId).toList();
        Page<Post> result = Page.of(page, size);
        result.setTotal(interactionPage.getTotal());
        if (postIds.isEmpty()) {
            result.setRecords(List.of());
            return result;
        }
        result.setRecords(postMapper.selectList(new LambdaQueryWrapper<Post>()
                .in(Post::getId, postIds)
                .isNull(Post::getDeletedAt)));
        return result;
    }

    public Post detail(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeletedAt() != null) {
            throw new BizException(ErrorCode.COMMUNITY_POST_NOT_FOUND, Map.of("postId", postId));
        }
        return post;
    }

    public Post detailForView(Long postId) {
        Post post = detail(postId);
        postMapper.update(null, new LambdaUpdateWrapper<Post>()
                .eq(Post::getId, postId)
                .setSql("view_count = COALESCE(view_count, 0) + 1"));
        post.setViewCount(safe(post.getViewCount()) + 1);
        return post;
    }

    public List<PostMedia> media(Long postId) {
        return mediaMapper.selectList(new LambdaQueryWrapper<PostMedia>()
                .eq(PostMedia::getPostId, postId)
                .orderByAsc(PostMedia::getSortOrder));
    }

    @Transactional
    public Map<String, Object> interactPost(Long postId, String actionType, boolean enabled) {
        Post post = detail(postId);
        Long userId = userService.currentUserId();
        String normalizedAction = normalize(actionType);
        Interaction existing = interactionMapper.selectOne(new LambdaQueryWrapper<Interaction>()
                .eq(Interaction::getUserId, userId)
                .eq(Interaction::getTargetType, "POST")
                .eq(Interaction::getTargetId, postId)
                .eq(Interaction::getActionType, normalizedAction));
        if (enabled && existing == null) {
            Interaction interaction = new Interaction();
            interaction.setUserId(userId);
            interaction.setTargetType("POST");
            interaction.setTargetId(postId);
            interaction.setActionType(normalizedAction);
            interaction.setCreatedAt(LocalDateTime.now());
            try {
                interactionMapper.insert(interaction);
                bumpPostCounter(post, normalizedAction, 1);
            } catch (DuplicateKeyException ignored) {
                enabled = true;
            }
        }
        if (!enabled && existing != null) {
            interactionMapper.deleteById(existing.getId());
            bumpPostCounter(post, normalizedAction, -1);
        }
        return Map.of("postId", postId, "actionType", normalizedAction, "enabled", enabled);
    }

    @Transactional
    public Post createPost(CommunityDtos.CreatePostRequest request) {
        List<CommunityDtos.MediaRequest> media = request.media() == null ? List.of() : request.media();
        contentSafetyService.ensureTextSafe("community_post", request.content());
        validateMedia(media);
        LocalDateTime now = LocalDateTime.now();
        Post post = new Post();
        post.setUserId(userService.currentUserId());
        post.setContent(request.content());
        post.setPostType(blankDefault(request.postType(), media.isEmpty() ? "TEXT" : "IMAGE"));
        post.setFeedVisibility(blankDefault(request.feedVisibility(), "PUBLIC"));
        post.setStatus("PUBLISHED");
        post.setLocationName(request.locationName());
        post.setTemplateId(request.templateId());
        post.setAllowOriginalDisplay(Boolean.TRUE.equals(request.allowOriginalDisplay()));
        post.setOriginalUploadMemberOnly(true);
        post.setLikeCount(0L);
        post.setFavoriteCount(0L);
        post.setCommentCount(0L);
        post.setViewCount(0L);
        post.setReportCount(0L);
        post.setHotScore(BigDecimal.ZERO);
        post.setPublishedAt(now);
        post.setExtensionJson("{}");
        post.setCreatedAt(now);
        post.setUpdatedAt(now);
        post.setVersion(0);
        postMapper.insert(post);

        for (int index = 0; index < media.size(); index++) {
            CommunityDtos.MediaRequest item = media.get(index);
            PostMedia postMedia = new PostMedia();
            postMedia.setPostId(post.getId());
            postMedia.setMediaType(normalize(item.mediaType()));
            postMedia.setSortOrder(index + 1);
            postMedia.setUrl(item.url());
            postMedia.setThumbnailUrl(item.thumbnailUrl());
            postMedia.setOriginalUrl(item.originalUrl());
            postMedia.setStorageKey(blankDefault(item.storageKey(), "community/dev/" + post.getId() + "/" + (index + 1)));
            postMedia.setOriginalStorageKey(item.originalStorageKey());
            postMedia.setWidth(item.width());
            postMedia.setHeight(item.height());
            postMedia.setDurationSeconds(item.durationSeconds());
            postMedia.setFileSize(item.fileSize());
            postMedia.setOriginalFileSize(item.originalFileSize());
            postMedia.setContentType(item.contentType());
            postMedia.setChecksum(item.checksum());
            postMedia.setExifJson(blankDefault(item.exifJson(), "{}"));
            postMedia.setModerationStatus("APPROVED");
            postMedia.setExtensionJson("{}");
            postMedia.setCreatedAt(now);
            mediaMapper.insert(postMedia);
        }
        return post;
    }

    public Page<Post> adminPosts(String status, int page, int size) {
        LambdaQueryWrapper<Post> query = new LambdaQueryWrapper<Post>()
                .isNull(Post::getDeletedAt)
                .orderByDesc(Post::getCreatedAt);
        if (status != null && !status.isBlank()) {
            query.eq(Post::getStatus, status);
        }
        return postMapper.selectPage(Page.of(page, size), query);
    }

    @Transactional
    public Post updatePostStatus(Long postId, String status) {
        Post post = detail(postId);
        post.setStatus(status);
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);
        return post;
    }

    public Page<PostComment> comments(Long postId, int page, int size) {
        detail(postId);
        return commentMapper.selectPage(Page.of(page, size), new LambdaQueryWrapper<PostComment>()
                .eq(PostComment::getPostId, postId)
                .isNull(PostComment::getDeletedAt)
                .orderByDesc(PostComment::getCreatedAt));
    }

    public Page<PostComment> adminComments(String status, int page, int size) {
        LambdaQueryWrapper<PostComment> query = new LambdaQueryWrapper<PostComment>()
                .isNull(PostComment::getDeletedAt)
                .orderByDesc(PostComment::getCreatedAt);
        if (status != null && !status.isBlank()) {
            query.eq(PostComment::getStatus, status);
        }
        return commentMapper.selectPage(Page.of(page, size), query);
    }

    @Transactional
    public PostComment createComment(Long postId, CommunityDtos.CreateCommentRequest request) {
        Post post = detail(postId);
        contentSafetyService.ensureTextSafe("community_comment", request.content());
        LocalDateTime now = LocalDateTime.now();
        PostComment comment = new PostComment();
        comment.setPostId(postId);
        comment.setUserId(userService.currentUserId());
        comment.setParentId(request.parentId());
        comment.setContent(request.content());
        comment.setStatus("VISIBLE");
        comment.setLikeCount(0L);
        comment.setReportCount(0L);
        comment.setExtensionJson("{}");
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        comment.setVersion(0);
        commentMapper.insert(comment);
        post.setCommentCount(safe(post.getCommentCount()) + 1);
        post.setUpdatedAt(now);
        postMapper.updateById(post);
        return comment;
    }

    @Transactional
    public PostComment updateCommentStatus(Long commentId, String status) {
        PostComment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getDeletedAt() != null) {
            throw new BizException(ErrorCode.COMMUNITY_COMMENT_NOT_FOUND, Map.of("commentId", commentId));
        }
        comment.setStatus(status);
        comment.setUpdatedAt(LocalDateTime.now());
        if ("DELETED".equals(status)) {
            comment.setDeletedAt(LocalDateTime.now());
        }
        commentMapper.updateById(comment);
        return comment;
    }

    @Transactional
    public Report report(CommunityDtos.ReportRequest request) {
        String targetType = normalize(request.targetType());
        contentSafetyService.ensureTextSafe("community_report_reason", request.reason());
        contentSafetyService.ensureTextSafe("community_report_description", request.description());
        if (!List.of("POST", "COMMENT", "USER").contains(targetType)) {
            throw new BizException(ErrorCode.COMMUNITY_REPORT_TARGET_INVALID, Map.of("targetType", request.targetType()));
        }
        LocalDateTime now = LocalDateTime.now();
        Report report = new Report();
        report.setReporterId(userService.currentUserId());
        report.setTargetType(targetType);
        report.setTargetId(request.targetId());
        report.setReason(request.reason());
        report.setDescription(request.description());
        report.setStatus("PENDING");
        report.setCreatedAt(now);
        reportMapper.insert(report);
        if ("POST".equals(targetType)) {
            Post post = detail(request.targetId());
            post.setReportCount(safe(post.getReportCount()) + 1);
            post.setUpdatedAt(now);
            postMapper.updateById(post);
        }
        return report;
    }

    public Page<Report> reports(String status, int page, int size) {
        LambdaQueryWrapper<Report> query = new LambdaQueryWrapper<Report>().orderByDesc(Report::getCreatedAt);
        if (status != null && !status.isBlank()) {
            query.eq(Report::getStatus, status);
        }
        return reportMapper.selectPage(Page.of(page, size), query);
    }

    @Transactional
    public Report handleReport(Long reportId, CommunityDtos.HandleReportRequest request) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BizException(ErrorCode.COMMUNITY_REPORT_NOT_FOUND, Map.of("reportId", reportId));
        }
        report.setStatus(blankDefault(request.status(), "HANDLED"));
        report.setHandleNote(request.handleNote());
        report.setHandledBy(userService.currentUserId());
        report.setHandledAt(LocalDateTime.now());
        reportMapper.updateById(report);
        return report;
    }

    private void validateMedia(List<CommunityDtos.MediaRequest> media) {
        long imageCount = media.stream().filter(item -> "IMAGE".equals(normalize(item.mediaType()))).count();
        if (imageCount > IMAGE_MAX_COUNT) {
            throw new BizException(ErrorCode.COMMUNITY_IMAGE_LIMIT, Map.of("max", IMAGE_MAX_COUNT, "actual", imageCount));
        }
        for (CommunityDtos.MediaRequest item : media) {
            String mediaType = normalize(item.mediaType());
            if ("IMAGE".equals(mediaType) && item.fileSize() != null && item.fileSize() > IMAGE_MAX_BYTES) {
                throw new BizException(ErrorCode.COMMUNITY_IMAGE_TOO_LARGE, Map.of("maxBytes", IMAGE_MAX_BYTES, "fileSize", item.fileSize()));
            }
            if ("VIDEO".equals(mediaType) && item.durationSeconds() != null && item.durationSeconds() > VIDEO_MAX_SECONDS) {
                throw new BizException(ErrorCode.COMMUNITY_VIDEO_TOO_LONG, Map.of("maxSeconds", VIDEO_MAX_SECONDS, "durationSeconds", item.durationSeconds()));
            }
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private String blankDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private long safe(Long value) {
        return value == null ? 0L : value;
    }

    private void bumpPostCounter(Post post, String actionType, int delta) {
        if ("LIKE".equals(actionType)) {
            post.setLikeCount(Math.max(0L, safe(post.getLikeCount()) + delta));
        } else if ("FAVORITE".equals(actionType)) {
            post.setFavoriteCount(Math.max(0L, safe(post.getFavoriteCount()) + delta));
        }
        post.setUpdatedAt(LocalDateTime.now());
        postMapper.updateById(post);
    }
}
