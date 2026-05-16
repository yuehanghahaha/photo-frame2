package com.renjian.liuyingpu.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.renjian.liuyingpu.common.ApiResponse;
import com.renjian.liuyingpu.community.entity.Post;
import com.renjian.liuyingpu.community.entity.Report;
import com.renjian.liuyingpu.community.mapper.PostMapper;
import com.renjian.liuyingpu.community.mapper.ReportMapper;
import com.renjian.liuyingpu.exporting.service.ExportEventService;
import com.renjian.liuyingpu.learning.entity.LearningArticle;
import com.renjian.liuyingpu.learning.mapper.LearningArticleMapper;
import com.renjian.liuyingpu.template.entity.FrameTemplate;
import com.renjian.liuyingpu.template.mapper.FrameTemplateMapper;
import com.renjian.liuyingpu.user.entity.User;
import com.renjian.liuyingpu.user.mapper.UserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/v1")
public class AdminController {
    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final ReportMapper reportMapper;
    private final FrameTemplateMapper templateMapper;
    private final LearningArticleMapper learningArticleMapper;
    private final ExportEventService exportEventService;

    public AdminController(UserMapper userMapper,
                           PostMapper postMapper,
                           ReportMapper reportMapper,
                           FrameTemplateMapper templateMapper,
                           LearningArticleMapper learningArticleMapper,
                           ExportEventService exportEventService) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.reportMapper = reportMapper;
        this.templateMapper = templateMapper;
        this.learningArticleMapper = learningArticleMapper;
        this.exportEventService = exportEventService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        LocalDateTime dayStart = LocalDateTime.now().minusDays(1);
        return ApiResponse.ok(Map.of(
                "newUsers", userMapper.selectCount(new LambdaQueryWrapper<User>().ge(User::getCreatedAt, dayStart)),
                "exports", exportEventService.countAll(),
                "posts", postMapper.selectCount(new LambdaQueryWrapper<Post>().isNull(Post::getDeletedAt)),
                "pendingReports", reportMapper.selectCount(new LambdaQueryWrapper<Report>().eq(Report::getStatus, "PENDING")),
                "templates", templateMapper.selectCount(new LambdaQueryWrapper<FrameTemplate>().isNull(FrameTemplate::getDeletedAt)),
                "learningArticles", learningArticleMapper.selectCount(new LambdaQueryWrapper<LearningArticle>().isNull(LearningArticle::getDeletedAt))
        ));
    }

    @GetMapping("/statistics/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.ok(Map.of(
                "cards", List.of(
                        Map.of("title", "总用户", "value", userMapper.selectCount(new LambdaQueryWrapper<User>().isNull(User::getDeletedAt))),
                        Map.of("title", "导出次数", "value", exportEventService.countAll()),
                        Map.of("title", "社区发帖", "value", postMapper.selectCount(new LambdaQueryWrapper<Post>().isNull(Post::getDeletedAt))),
                        Map.of("title", "互学文章", "value", learningArticleMapper.selectCount(new LambdaQueryWrapper<LearningArticle>().isNull(LearningArticle::getDeletedAt))),
                        Map.of("title", "待处理举报", "value", reportMapper.selectCount(new LambdaQueryWrapper<Report>().eq(Report::getStatus, "PENDING"))),
                        Map.of("title", "导出成功", "value", exportEventService.countSuccess()),
                        Map.of("title", "导出失败", "value", exportEventService.countFailed())
                ),
                "errorRanking", exportEventService.errorRanking()
        ));
    }
}
