package com.renjian.liuyingpu.learning;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.entity.LearningCategory;
import com.renjian.liuyingpu.learning.service.LearningService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/learning")
public class LearningController {
    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<LearningCategory>> categories() {
        return ApiResponse.ok(learningService.categories());
    }

    @GetMapping("/articles")
    public ApiResponse<Page<LearningArticle>> articles(@RequestParam(required = false) String category,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.articles(category, page, size));
    }

    @GetMapping("/articles/hot")
    public ApiResponse<Page<LearningArticle>> hot(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.hot(page, size));
    }

    @GetMapping("/articles/liked")
    public ApiResponse<Page<LearningArticle>> liked(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.myInteractedArticles("LIKE", page, size));
    }

    @GetMapping("/articles/favorited")
    public ApiResponse<Page<LearningArticle>> favorited(@RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.myInteractedArticles("FAVORITE", page, size));
    }

    @GetMapping("/articles/{articleId}")
    public ApiResponse<LearningArticle> detail(@PathVariable Long articleId) {
        return ApiResponse.ok(learningService.detail(articleId));
    }

    @PostMapping("/articles/submissions")
    public ApiResponse<LearningArticle> submit(@Valid @RequestBody com.renjian.liuyingpu.learning.dto.LearningDtos.ArticleRequest request) {
        return ApiResponse.ok(learningService.submitArticle(request));
    }

    @PostMapping("/articles/{articleId}/like")
    public ApiResponse<Map<String, Object>> like(@PathVariable Long articleId) {
        return ApiResponse.ok(learningService.interactArticle(articleId, "LIKE", true));
    }

    @DeleteMapping("/articles/{articleId}/like")
    public ApiResponse<Map<String, Object>> unlike(@PathVariable Long articleId) {
        return ApiResponse.ok(learningService.interactArticle(articleId, "LIKE", false));
    }

    @PostMapping("/articles/{articleId}/favorite")
    public ApiResponse<Map<String, Object>> favorite(@PathVariable Long articleId) {
        return ApiResponse.ok(learningService.interactArticle(articleId, "FAVORITE", true));
    }

    @DeleteMapping("/articles/{articleId}/favorite")
    public ApiResponse<Map<String, Object>> unfavorite(@PathVariable Long articleId) {
        return ApiResponse.ok(learningService.interactArticle(articleId, "FAVORITE", false));
    }
}
