# 2026-05-16 Android 结构拆分与个人中心补充

## 本轮完成

- Android Compose 入口从单个 `LiuyingpuApp.kt` 拆分为按页面维护：
  - `LiuyingpuApp.kt`：认证状态、底部四栏导航和页面分发。
  - `LoginScreen.kt`：验证码登录。
  - `FrameScreen.kt`：留影模板、导入、导出和预览。
  - `CommunityScreen.kt`：社区发布、流筛选、帖子详情、评论、举报、作者主页。
  - `LearningScreen.kt`：互学分类、文章列表、点赞和收藏。
  - `MineScreen.kt`：个人中心。
- 修复社区页筛选入口重复展示问题，保留关注、主题活动、推荐、最新四个入口。
- 修正社区发布区过期文案，明确当前已支持文字和最多 9 张图片发布。
- Android 网络层新增个人中心聚合入口：
  - `myLearningArticles`
  - `myFavoriteLearningArticles`
  - `myFavoriteTemplates`
  - `myExportRecords`
- 个人中心新增独立区块：
  - 我的互学内容
  - 我收藏的互学
  - 我的模板收藏
  - 我的导出记录

## 验证结果

```bash
cd android-app
.\gradlew.bat :app:assembleDebug
```

结果：通过。

## 后续建议

- 将社区详情和作者主页从弹窗升级为独立页面，减少弹窗内承载过多内容。
- 接入图片加载库或原生图片加载组件，让社区帖子流和详情展示真实媒体缩略图。
- 继续把 Android 网络 DTO 按业务模块拆分，避免 `BackendClient.kt` 继续膨胀。
