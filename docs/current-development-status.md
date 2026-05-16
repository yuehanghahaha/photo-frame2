# 当前开发状态

更新时间：2026-05-16

## 本轮新增

### 后端

- 新增后台限流观察接口：
  - `GET /api/admin/v1/security/rate-limits`
  - 返回限流开关、本地降级开关、Redis 可用性、本地计数器数量和全部限流规则。
  - 返回每条规则的命中次数和拦截次数统计。
- 新增 Redis 优先、本地降级的通用限流底座：
  - 新增 `RateLimitService`、`RateLimitInterceptor`、`RateLimitProperties`。
  - Redis 可用时使用 `INCR + EXPIRE` 做固定窗口限流。
  - Redis 不可用时按配置降级到单机内存计数，避免开发或短时故障时接口完全不可用。
  - 限流命中会返回 `RJLP-SYS-1005`，同时带上 `X-RateLimit-*` 与 `Retry-After` 响应头。
  - 已覆盖验证码发送、验证码登录、后台登录、上传准备/完成、社区发帖、评论、举报、点赞收藏、后台写操作。
- OSS 上传从占位推进为服务端签名直传：
  - `POST /api/v1/uploads/prepare` 在配置 OSS endpoint 和 AccessKey 后返回 `OSS_POST_POLICY`。
  - 签名策略限制对象 Key、Content-Type、文件大小和有效期。
  - 未配置 endpoint 时保留 `LOCAL_MOCK`，方便本地开发。
  - 新增 `OssPostPolicySigner`，不向客户端下发 AccessKeySecret。
  - 配置 endpoint 但未配置密钥时返回 `RJLP-FILE-5007`。
  - 新增 STS 配置支撑，配置 `ALIYUN_OSS_STS_ROLE_ARN` 后上传准备进入 `OSS_STS_REQUIRED` 模式。
- 新增文本内容安全基础服务 `ContentSafetyService`，覆盖社区发帖、评论、举报文本、互学文章和互学投稿。
- 新增用户互学投稿接口：
  - `POST /api/v1/learning/articles/submissions`
  - 投稿进入 `PENDING` 审核和 `DRAFT` 状态，由后台审核发布。
- 后台 RBAC 与审计已落地：
  - `admin_roles`、`admin_user_roles`、`admin_audit_logs` 已接入实体、Mapper、Service。
  - `AdminSecurityInterceptor` 对 `/api/admin/**` 按路径和方法做权限校验。
  - `AdminAuditService` 会在后台写操作完成后写入审计日志。
  - `V5__admin_rbac_seed.sql` 初始化 `super_admin`、`content_operator`、`viewer` 三个角色。
- 新增后台权限接口：
  - `GET /api/admin/v1/security/permissions`
  - `GET /api/admin/v1/security/roles`
  - `POST /api/admin/v1/security/roles`
  - `PUT /api/admin/v1/security/roles/{roleId}`
  - `GET /api/admin/v1/security/admins`
  - `GET /api/admin/v1/security/admins/{adminId}/roles`
  - `PUT /api/admin/v1/security/admins/{adminId}/roles`
  - `GET /api/admin/v1/security/audit-logs`
- 新增测试：
  - `AdminSecurityServiceTest`
  - `StorageServiceTest`
  - `RateLimitServiceTest`

### 后台管理

- 新增“限流观察”页面：
  - 展示限流开关、Redis 状态、本地降级、本地计数器数量。
  - 展示验证码、登录、上传、社区互动、后台写操作等规则。
  - 展示每条规则的命中和拦截统计。
- 后台主菜单中文显示已恢复为正常文案。
- 新增“权限审计”菜单与页面。
- 权限审计页包含当前权限展示、角色列表、新建/编辑角色、管理员角色分配、最近审计日志。
- 权限审计页支持管理员 ID、动作关键词筛选和审计详情查看。
- 模板设计器新增 Logo 占位图层、位置滑块、撤销和重做。
- 文件台账页面整理为正常中文，并展示上传模式、对象链接和刷新入口。
- 后台布局中文显示已整理为正常文案。

### Android

- Android Compose 入口已按页面拆分：
  - `LiuyingpuApp.kt` 只保留认证、底部导航和页面分发。
  - `LoginScreen.kt`、`FrameScreen.kt`、`CommunityScreen.kt`、`LearningScreen.kt`、`MineScreen.kt` 分别承载对应页面。
- 社区页已清理重复筛选入口，保留关注、主题活动、推荐、最新四个流入口。
- 社区页新增 Feed、帖子详情、作者主页三种页面状态，帖子详情和作者主页已从弹窗升级为页面视图。
- 社区页继续拆分为 `CommunityFeedScreen.kt`、`CommunityPostDetailScreen.kt`、`CommunityAuthorProfileScreen.kt`。
- 社区帖子详情已接入真实媒体缩略图加载。
- 互学页新增推荐/热门榜切换、分类筛选和文章详情页。
- 互学页新增基础 Markdown 渲染和用户投稿入口。
- 个人中心新增我的互学内容、我收藏的互学、我的模板收藏、我的导出记录。
- `BackendClient` 新增 `myLearningArticles`、`myFavoriteLearningArticles`、`myFavoriteTemplates`、`myExportRecords`、`hotLearningArticles`、`learningArticleDetail`、`submitLearningArticle`。
- 社区发布已接入图片选择与图片帖发布：
  - 支持最多选择 9 张图片。
  - 发布时逐张走 `uploadImage`，再调用 `createImagePost`。
  - 支持上传进度条和当前上传文案。
  - 仍保留文字动态发布。
- `BackendClient` 新增 OSS 直传能力：
  - `prepareUpload`
  - `uploadImage`
  - `completeUpload`
  - `createImagePost`
- Android 直传流程支持进度回调，并在完成后回写后端文件状态。

## 已验证

```bash
cd backend
mvn test
```

结果：通过，13 个测试全部成功。

```bash
cd admin-web
npm.cmd run build
```

结果：通过。

```bash
cd android-app
.\gradlew.bat :app:assembleDebug
```

结果：通过。

## 下一步建议

1. Android 社区将真实缩略图从详情页扩展到 Feed 流。
2. 后台限流观察继续增强：高风险 IP/账号和规则动态配置。
3. 后台审计继续增强：导出和风险操作二次确认。
4. OSS 生产环境接入阿里云 STS AssumeRole 临时凭证签发。
5. 模板设计器继续向完整画布编辑器推进：拖拽图层、参考线和素材面板。
6. Android 网络 DTO 继续按业务模块拆分，避免 `BackendClient.kt` 继续膨胀。
7. Android 互学补收藏榜和更完整 Markdown 渲染。
