# 安全复查记录

更新时间：2026-05-15

## 已加固

1. 后台认证边界
   - `/api/admin/**` 必须存在管理员身份。
   - 开发期可用 `X-Dev-Admin-Id` 或 `admin/admin123456` 快速进入。
   - 生产环境关闭 dev bypass 后，必须通过 `admin_users.password_hash` 的 BCrypt 校验换取 Admin token。

2. 生产启动保护
   - `prod` profile 下如果开启 `app.security.dev-bypass-enabled`，应用会启动失败。
   - `prod` profile 下如果仍使用默认 `APP_TOKEN_SECRET=dev-only-change-me` 或密钥长度不足 32，应用会启动失败。

3. 后台 RBAC
   - 已有后台角色、管理员角色关系和权限点校验。
   - 支持 `*` 超级权限和 `templates:*` 这类领域通配权限。
   - 预置 `super_admin`、`content_operator`、`viewer` 三种角色。

4. 后台审计
   - 后台写操作会记录管理员 ID、动作、目标、请求 ID、IP、User-Agent、响应状态。
   - 管理员登录成功会记录 `admin.auth.login`。
   - 后台管理端已有“权限审计”页面，可查看角色、管理员授权和最近审计日志。

5. OSS 上传安全
   - 后端已支持 OSS Post Policy 服务端签名。
   - 客户端只拿到限时、限对象、限类型、限大小的上传表单字段。
   - `ALIYUN_OSS_ACCESS_KEY_SECRET` 不会下发到客户端。
   - 配置了 OSS endpoint 但缺少 AccessKey 时会返回 `RJLP-FILE-5007`，避免假装上传成功。

6. 高频接口限流
   - 已新增 Redis 优先的固定窗口限流。
   - Redis 短时不可用时可降级到本地内存计数，避免非核心依赖故障造成主流程完全不可用。
   - 已覆盖验证码发送、验证码登录、后台登录、上传准备/完成、社区发布、评论、举报、点赞收藏、后台写操作。
   - 命中限流时返回 `RJLP-SYS-1005`，并带 `Retry-After`。
   - 后台已有“限流观察”页，可查看开关、Redis 状态、本地降级和规则列表。

7. 前端开发身份
   - `admin-web/src/api/client.ts` 仅在 Vite 开发模式或显式配置 `VITE_DEV_ADMIN_ID` 时发送 `X-Dev-Admin-Id`。
   - 生产环境无开发身份且无 Admin token 时会进入 `/login`。

## 剩余风险

1. OSS 还可继续升级为 STS
   - 当前是后端持有 AccessKey 并签 Post Policy。
   - 生产更推荐接入阿里云 STS AssumeRole，进一步降低长期密钥暴露面。

2. 限流还需运营可观测
   - 当前已能查看规则和运行状态。
   - 后续建议统计规则命中次数、高风险 IP/账号，并支持规则动态配置。

3. 后台权限仍可继续细化
   - 当前按模块级权限控制。
   - 后续可细化到按钮级、字段级、数据范围级权限。

4. 内容安全与风控待接入
   - 社区图片/视频、评论、互学投稿需要内容审核。
   - 举报处理需要状态流转、复核、封禁联动。

5. 依赖漏洞扫描需在 CI 中持续执行
   - npm 生产依赖审计此前已通过。
   - Java OWASP Dependency-Check 首次拉库超时，建议在网络稳定的 CI 环境补跑。
