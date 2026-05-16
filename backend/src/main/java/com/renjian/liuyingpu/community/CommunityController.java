package com.renjian.liuyingpu.community;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.community.dto.CommunityDtos;
import com.renjian.liuyingpu.community.entity.Post;
import com.renjian.liuyingpu.community.entity.PostComment;
import com.renjian.liuyingpu.community.entity.PostMedia;
import com.renjian.liuyingpu.community.entity.Report;
import com.renjian.liuyingpu.community.service.CommunityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CommunityController {
    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping("/feed/recommend")
    public ApiResponse<Page<Post>> recommend(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.feed("recommend", page, size));
    }

    @GetMapping("/feed/latest")
    public ApiResponse<Page<Post>> latest(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.feed("latest", page, size));
    }

    @GetMapping("/feed/following")
    public ApiResponse<Page<Post>> following(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.feed("following", page, size));
    }

    @GetMapping("/feed/topics")
    public ApiResponse<Page<Post>> topics(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.feed("topics", page, size));
    }

    @PostMapping("/posts")
    public ApiResponse<Post> createPost(@Valid @RequestBody CommunityDtos.CreatePostRequest request) {
        return ApiResponse.ok(communityService.createPost(request));
    }

    @GetMapping("/posts/{postId}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long postId) {
        Post post = communityService.detailForView(postId);
        List<PostMedia> media = communityService.media(postId);
        return ApiResponse.ok(Map.of("post", post, "media", media));
    }

    @PostMapping("/posts/{postId}/like")
    public ApiResponse<Map<String, Object>> like(@PathVariable Long postId) {
        return ApiResponse.ok(communityService.interactPost(postId, "LIKE", true));
    }

    @DeleteMapping("/posts/{postId}/like")
    public ApiResponse<Map<String, Object>> unlike(@PathVariable Long postId) {
        return ApiResponse.ok(communityService.interactPost(postId, "LIKE", false));
    }

    @PostMapping("/posts/{postId}/favorite")
    public ApiResponse<Map<String, Object>> favorite(@PathVariable Long postId) {
        return ApiResponse.ok(communityService.interactPost(postId, "FAVORITE", true));
    }

    @DeleteMapping("/posts/{postId}/favorite")
    public ApiResponse<Map<String, Object>> unfavorite(@PathVariable Long postId) {
        return ApiResponse.ok(communityService.interactPost(postId, "FAVORITE", false));
    }

    @GetMapping("/posts/{postId}/comments")
    public ApiResponse<Page<PostComment>> comments(@PathVariable Long postId,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.comments(postId, page, size));
    }

    @PostMapping("/posts/{postId}/comments")
    public ApiResponse<PostComment> comment(@PathVariable Long postId,
                                            @Valid @RequestBody CommunityDtos.CreateCommentRequest request) {
        return ApiResponse.ok(communityService.createComment(postId, request));
    }

    @DeleteMapping("/comments/{commentId}")
    public ApiResponse<PostComment> deleteComment(@PathVariable Long commentId) {
        return ApiResponse.ok(communityService.updateCommentStatus(commentId, "DELETED"));
    }

    @PostMapping("/reports")
    public ApiResponse<Report> report(@Valid @RequestBody CommunityDtos.ReportRequest request) {
        return ApiResponse.ok(communityService.report(request));
    }
}
