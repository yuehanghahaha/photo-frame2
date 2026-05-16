package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.community.dto.CommunityDtos;
import com.renjian.liuyingpu.community.entity.Post;
import com.renjian.liuyingpu.community.entity.PostComment;
import com.renjian.liuyingpu.community.entity.Report;
import com.renjian.liuyingpu.community.service.CommunityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/community")
public class AdminCommunityController {
    private final CommunityService communityService;

    public AdminCommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping("/posts")
    public ApiResponse<Page<Post>> posts(@RequestParam(required = false) String status,
                                         @RequestParam(defaultValue = "1") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.adminPosts(status, page, size));
    }

    @PutMapping("/posts/{postId}/status")
    public ApiResponse<Post> updatePostStatus(@PathVariable Long postId,
                                              @Valid @RequestBody CommunityDtos.UpdateStatusRequest request) {
        return ApiResponse.ok(communityService.updatePostStatus(postId, request.status()));
    }

    @GetMapping("/comments")
    public ApiResponse<Page<PostComment>> comments(@RequestParam(required = false) String status,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.adminComments(status, page, size));
    }

    @PutMapping("/comments/{commentId}/status")
    public ApiResponse<PostComment> updateCommentStatus(@PathVariable Long commentId,
                                                        @Valid @RequestBody CommunityDtos.UpdateStatusRequest request) {
        return ApiResponse.ok(communityService.updateCommentStatus(commentId, request.status()));
    }

    @GetMapping("/reports")
    public ApiResponse<Page<Report>> reports(@RequestParam(required = false) String status,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.reports(status, page, size));
    }

    @PostMapping("/reports/{reportId}/handle")
    public ApiResponse<Report> handleReport(@PathVariable Long reportId,
                                            @RequestBody CommunityDtos.HandleReportRequest request) {
        return ApiResponse.ok(communityService.handleReport(reportId, request));
    }
}
