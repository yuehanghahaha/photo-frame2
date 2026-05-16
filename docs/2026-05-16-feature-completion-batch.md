# 2026-05-16 功能收口批次

## 本轮完成

### Android

- 社区帖子详情接入真实媒体缩略图加载：
  - 新增 `RemoteImage.kt`，使用原生 `HttpURLConnection + BitmapFactory` 加载远程图片，不引入额外依赖。
  - 帖子详情页优先展示 `thumbnailUrl`，为空时回退 `url`。
- 互学正文新增基础 Markdown 渲染：
  - 新增 `MarkdownText.kt`。
  - 支持标题、列表、引用和普通段落的基础排版。
- 互学新增投稿入口：
  - 支持选择分类、填写标题、摘要和 Markdown 正文。
  - 投稿提交后进入后端 `PENDING` 审核状态。

### 后端

- 新增用户互学投稿接口：`POST /api/v1/learning/articles/submissions`。
- 新增文本内容安全基础服务 `ContentSafetyService`，覆盖社区发帖、评论、举报文本、互学文章和互学投稿。
- 限流服务新增规则级命中次数 `hits` 和拦截次数 `blocked`。
- OSS 新增 STS 配置支撑：`ALIYUN_OSS_STS_ROLE_ARN`、`ALIYUN_OSS_STS_REGION_ID`。

### 后台管理

- 限流观察页新增每条规则的命中和拦截统计。
- 审计日志页新增管理员 ID、动作关键词筛选和审计详情弹窗。
- 模板设计器新增 Logo 占位图层、Logo 位置滑块、撤销/重做，并保存到模板 JSON 的 `LOGO_PLACEHOLDER` 图层。

## 验证结果

```bash
cd android-app
.\gradlew.bat :app:assembleDebug
```

结果：通过。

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

## 说明

- OSS STS 本轮完成生产配置支撑和模式切换边界；真正向阿里云 STS AssumeRole 换取临时凭证仍需接入阿里云 SDK 或企业侧统一凭证服务。
- 内容安全本轮完成本地文本安全基线；图片/视频审核和第三方文本审核可以在 `ContentSafetyService` 后继续扩展。
