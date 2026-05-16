package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.learning.dto.LearningDtos;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.entity.LearningCategory;
import com.renjian.liuyingpu.learning.service.LearningService;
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
@RequestMapping("/api/admin/v1/learning")
public class AdminLearningController {
    private final LearningService learningService;

    public AdminLearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/articles")
    public ApiResponse<Page<LearningArticle>> articles(@RequestParam(required = false) String status,
                                                       @RequestParam(required = false) String reviewStatus,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.adminArticles(status, reviewStatus, page, size));
    }

    @PostMapping("/articles")
    public ApiResponse<LearningArticle> createArticle(@Valid @RequestBody LearningDtos.ArticleRequest request) {
        return ApiResponse.ok(learningService.createArticle(request));
    }

    @PutMapping("/articles/{articleId}")
    public ApiResponse<LearningArticle> updateArticle(@PathVariable Long articleId,
                                                      @Valid @RequestBody LearningDtos.ArticleRequest request) {
        return ApiResponse.ok(learningService.updateArticle(articleId, request));
    }

    @PostMapping("/articles/{articleId}/review")
    public ApiResponse<LearningArticle> review(@PathVariable Long articleId,
                                               @RequestBody LearningDtos.ReviewRequest request) {
        return ApiResponse.ok(learningService.review(articleId, request));
    }

    @PostMapping("/categories")
    public ApiResponse<LearningCategory> createCategory(@Valid @RequestBody LearningDtos.CategoryRequest request) {
        return ApiResponse.ok(learningService.createCategory(request));
    }
}
