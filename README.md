# 人间留影铺

人间留影铺是一个摄影生态应用项目。当前核心能力是为 JPEG/PNG 照片添加优雅边框，并逐步扩展社区、互学、创作者、会员和后台运营能力。

## 技术栈

- Android：Kotlin + Jetpack Compose
- 后台管理：React + TypeScript + Ant Design + ECharts
- 后端：JDK 17 + Spring Boot + MyBatis-Plus
- 数据库：MySQL
- 缓存：Redis
- 存储：阿里云 OSS

## 目录

```text
android-app/   Android 原生客户端
admin-web/     React 后台管理
backend/       Spring Boot 后端
deploy/        本地开发和部署配置
docs/          产品和开发文档
scripts/       辅助脚本
```

## 当前已完成

- 后端统一响应、错误码、traceId、验证码登录框架、正式 Admin token、开发期身份绕过。
- 后端模板、模板版本、魔药、社区、评论、举报、用户、互学、上传文件台账、导出事件、系统配置等核心实体、Mapper、Service 和 API。
- 后台管理 API 已有认证边界、正式管理员登录、RBAC 权限校验和后台操作审计。
- 高频接口已有 Redis 优先、本地降级的限流保护，覆盖验证码、登录、上传、社区互动和后台写操作。
- OSS 上传已支持服务端 Post Policy 签名直传；未配置 OSS endpoint 时保留本地 mock。
- 后台管理已有仪表盘、统计、模板、社区、互学、用户、文件台账、权限审计、系统配置页面。
- 后台模板页已接入可视化模板设计器，可调整颜色、留白、圆角、文字、EXIF 区、图层、默认导出格式和 JPEG 质量。
- Android 已有四栏导航：留影、社区、互学、我的。
- Android 留影支持热门模板读取、JPEG/PNG 导入、JPEG/PNG 导出、JPEG 质量滑块、批量最多 10 张、导出进度和导出事件上报。
- Android 会读取后台模板 JSON，并应用颜色、留白、文字、EXIF 开关、图层和导出默认值。
- Android 网络层已支持 OSS 直传、进度回调、完成回写和图片帖发布接口封装。
- Android 社区已支持推荐流/最新流读取、文字动态发布、图片选择、图片上传、图片帖发布、帖子点赞、帖子收藏。
- Android 社区帖子详情和作者主页已从弹窗升级为页面视图，举报保留短流程弹窗。
- Android 社区已继续拆分为 Feed、帖子详情、作者主页三个屏幕文件。
- Android 社区帖子详情已展示真实媒体缩略图。
- Android 代码已按登录、留影、社区、互学、我的页面拆分，避免主界面文件继续堆叠。
- Android 个人中心已接入我的帖子、收藏/点赞帖子、互学内容、模板收藏和导出记录。
- Android 互学已支持基础 Markdown 渲染和用户投稿入口。
- 后台新增限流观察页，可查看限流开关、Redis 状态、本地降级状态和规则列表。
- 后台限流观察已展示规则级命中/拦截统计，权限审计已支持筛选和详情查看。
- 后台模板设计器已补 Logo 占位图层、位置滑块、撤销和重做。
- Android 互学已支持分类/文章读取、推荐/热门切换、文章详情、文章点赞、文章收藏。
- 后端已新增文本内容安全基础拦截，覆盖社区和互学核心文本入口。
- OSS 上传已新增 STS 配置支撑，配置角色 ARN 后进入 `OSS_STS_REQUIRED` 模式。
- 本地开发 Docker Compose 包含 MySQL + Redis。

## OSS 配置

本地开发不配置 `ALIYUN_OSS_ENDPOINT` 时，上传准备接口返回 `LOCAL_MOCK`。

生产或联调 OSS 直传时至少配置：

```bash
ALIYUN_OSS_ENDPOINT=oss-cn-hangzhou.aliyuncs.com
ALIYUN_OSS_ACCESS_KEY_ID=your-access-key-id
ALIYUN_OSS_ACCESS_KEY_SECRET=your-access-key-secret
ALIYUN_OSS_BUCKET_PUBLIC=rjlp-public-assets
ALIYUN_OSS_BUCKET_COMMUNITY=rjlp-community-media
ALIYUN_OSS_BUCKET_PRIVATE=rjlp-private-assets
ALIYUN_OSS_UPLOAD_EXPIRE_MINUTES=15
```

如果使用 CDN 或自定义域名，可以配置：

```bash
ALIYUN_OSS_PUBLIC_BASE_URL=https://static.example.com
```

当前实现是后端持有 AccessKey 并签发限时 Post Policy。生产更推荐继续升级为阿里云 STS AssumeRole。

## 限流配置

默认开启限流：

```bash
APP_RATE_LIMIT_ENABLED=true
APP_RATE_LIMIT_LOCAL_FALLBACK=true
```

当前保护规则：

- 验证码发送：每 IP 每 60 秒 5 次。
- 验证码登录：每 IP 每 60 秒 10 次。
- 后台登录：每 IP 每 60 秒 10 次。
- 上传准备：每用户每 60 秒 30 次。
- 上传完成：每用户每 60 秒 60 次。
- 社区发帖：每用户每 60 秒 10 次。
- 社区评论：每用户每 60 秒 20 次。
- 举报：每用户每 10 分钟 10 次。
- 点赞收藏：每用户每 60 秒 120 次。
- 后台写操作：每管理员每 60 秒 120 次。

命中限流时返回 `RJLP-SYS-1005`，响应头包含 `X-RateLimit-*` 和 `Retry-After`。

## 后台登录说明

开发期：

- 可使用 `admin/admin123456` 登录后台。
- 也可在 Vite 开发模式下通过 `X-Dev-Admin-Id` 快速进入。

生产期：

- 必须关闭 `APP_DEV_BYPASS`。
- 必须设置长度不少于 32 的 `APP_TOKEN_SECRET`。
- 需要先在 `admin_users` 写入启用状态管理员和 BCrypt 密码哈希。
- 建议给首个管理员分配 `super_admin` 角色。

## 本地启动

基础设施：

```bash
cd deploy
docker compose up -d
```

后端：

```bash
cd backend
mvn spring-boot:run
```

后台管理：

```bash
cd admin-web
npm.cmd install
npm.cmd run dev
```

Android：

```bash
cd android-app
.\gradlew.bat :app:assembleDebug
```

项目没有要求全局 Gradle；Android 已配置 Gradle Wrapper，使用 `gradlew.bat` 构建即可。

## 验证

```bash
cd backend
mvn test

cd ../admin-web
npm.cmd run build

cd ../android-app
.\gradlew.bat :app:assembleDebug
```

## 后续重点

- 后台限流观察继续增强：高风险 IP/账号和规则动态配置。
- Android 社区将真实缩略图从详情页扩展到 Feed 流。
- Android 互学补收藏榜和更完整 Markdown 渲染。
- Android 网络 DTO 继续按业务模块拆分，避免 `BackendClient.kt` 继续膨胀。
- 后台模板设计器继续增强为完整画布：拖拽图层、参考线和素材面板。
- 安全复查记录见 [docs/security-review.md](docs/security-review.md)。
- 详细方案见 [docs/renjian-liuyingpu-development-spec.md](docs/renjian-liuyingpu-development-spec.md)。
