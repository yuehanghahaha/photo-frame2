package com.renjian.liuyingpu.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.community.entity.Post;
import com.renjian.liuyingpu.community.service.CommunityService;
import com.renjian.liuyingpu.exporting.entity.ExportEvent;
import com.renjian.liuyingpu.exporting.service.ExportEventService;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.service.LearningService;
import com.renjian.liuyingpu.template.entity.FrameTemplate;
import com.renjian.liuyingpu.template.entity.MagicPotion;
import com.renjian.liuyingpu.template.service.PotionService;
import com.renjian.liuyingpu.template.service.TemplateService;
import com.renjian.liuyingpu.user.entity.User;
import com.renjian.liuyingpu.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserController {
    private final UserService userService;
    private final CommunityService communityService;
    private final LearningService learningService;
    private final TemplateService templateService;
    private final PotionService potionService;
    private final ExportEventService exportEventService;

    public UserController(UserService userService,
                          CommunityService communityService,
                          LearningService learningService,
                          TemplateService templateService,
                          PotionService potionService,
                          ExportEventService exportEventService) {
        this.userService = userService;
        this.communityService = communityService;
        this.learningService = learningService;
        this.templateService = templateService;
        this.potionService = potionService;
        this.exportEventService = exportEventService;
    }

    @GetMapping("/me")
    public ApiResponse<User> me() {
        return ApiResponse.ok(userService.current());
    }

    @GetMapping("/users/{userId}")
    public ApiResponse<User> profile(@PathVariable Long userId) {
        return ApiResponse.ok(userService.detail(userId));
    }

    @GetMapping("/users/{userId}/profile")
    public ApiResponse<User> profileAlias(@PathVariable Long userId) {
        return ApiResponse.ok(userService.detail(userId));
    }

    @GetMapping("/users/{userId}/posts")
    public ApiResponse<Page<Post>> userPosts(@PathVariable Long userId,
                                             @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                             @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.userPosts(userId, page, size));
    }

    @GetMapping("/users/{userId}/learning-articles")
    public ApiResponse<Page<LearningArticle>> userLearningArticles(@PathVariable Long userId,
                                                                   @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                                   @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.userArticles(userId, page, size));
    }

    @GetMapping("/me/posts")
    public ApiResponse<Page<Post>> myPosts(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                           @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.userPosts(userService.currentUserId(), page, size));
    }

    @GetMapping("/me/favorite-posts")
    public ApiResponse<Page<Post>> myFavoritePosts(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                   @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.myInteractedPosts("FAVORITE", page, size));
    }

    @GetMapping("/me/liked-posts")
    public ApiResponse<Page<Post>> myLikedPosts(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(communityService.myInteractedPosts("LIKE", page, size));
    }

    @GetMapping("/me/favorite-templates")
    public ApiResponse<Page<FrameTemplate>> myFavoriteTemplates(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                                @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(templateService.favorites(page, size));
    }

    @GetMapping("/me/potions")
    public ApiResponse<Page<MagicPotion>> myPotions(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                    @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(potionService.list(page, size));
    }

    @GetMapping("/me/learning-articles")
    public ApiResponse<Page<LearningArticle>> myLearningArticles(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                                 @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.userArticles(userService.currentUserId(), page, size));
    }

    @GetMapping("/me/favorite-learning-articles")
    public ApiResponse<Page<LearningArticle>> myFavoriteLearningArticles(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                                         @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(learningService.myInteractedArticles("FAVORITE", page, size));
    }

    @GetMapping("/me/export-records")
    public ApiResponse<Page<ExportEvent>> myExportRecords(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
                                                          @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(exportEventService.myList(page, size));
    }

    @PostMapping("/users/{userId}/follow")
    public ApiResponse<Map<String, Object>> follow(@PathVariable Long userId) {
        return ApiResponse.ok(userService.follow(userId, true));
    }

    @PostMapping("/users/{userId}/unfollow")
    public ApiResponse<Map<String, Object>> unfollow(@PathVariable Long userId) {
        return ApiResponse.ok(userService.follow(userId, false));
    }

    @PostMapping("/users/{userId}/force-upgrade")
    public ApiResponse<User> forceUpgrade(@PathVariable Long userId) {
        return ApiResponse.ok(userService.forceUpgrade(userId));
    }
}
