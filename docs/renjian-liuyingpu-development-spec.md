# 人间留影铺开发计划文档

版本：v0.5  
日期：2026-05-14  
项目：人间留影铺  
客户端：Android 原生，Kotlin + Jetpack Compose  
后台管理：React + TypeScript  
后端：JDK 17 + Spring Boot  
数据库：MySQL  

---

## 0. 本版更新摘要

本版根据最新需求重写并补充：

1. 图片输入仅支持 **JPEG、PNG**。
2. 输出支持 **JPEG、PNG**；JPEG 输出质量使用可视化滑块，默认值 **95**。
3. 底部导航固定为：**留影、社区、互学、我的**。
4. 模板浏览、分类、搜索、收藏全部并入 **留影**。
5. 用户保存的处理方案统一命名为 **魔药**。
6. 新增 **互学栏目**：摄影学习资料、分类、热门/高赞/收藏榜、后台审核、精英用户发布。
7. 新增 **原力升级**：用户主页每人每周可给同一用户 1 个原力点，永久累计，1-9 级。
8. 社区支持图片和视频，图片单张当前上限 50MB，最多 9 张；视频不超过 2 分钟。
9. App 正常模式必须有用户身份才可进入主页；开发期可使用自动开发用户免手动登录。
10. 后台管理尽量傻瓜式，模板编辑、热门配置、互学审核、社区审核均不要求改代码。
11. 数据库为会员、收费、创作者、自定义模板、原图上传、未来修图留下字段。
12. 对几十 MB 大图做导入、预览、导出、进度条和内存安全设计。
13. 已确定：正式登录采用验证码登录，后台组件库使用 Ant Design，ORM 使用 MyBatis-Plus，云存储使用阿里云 OSS。
14. 本轮体检补充：验证码登录细则、后台 RBAC、OSS 文件台账、站内搜索、通知、系统配置、部署备份、隐私合规和仍需确认事项。

---

## 1. 调研摘要

### 1.1 光影边框与相邻产品启发

公开资料显示，“光影边框APP”强调参数边框、Logo 边框、自定义 Logo、签名、保存本地方案、批量生成、原图/高质量导出、非必要少打扰登录等能力。其核心不是单纯贴一个边框图片，而是围绕照片、EXIF 参数、Logo、文字、边距、模板、导出质量做完整渲染。

同类产品和网页工具常见方向：

1. **参数边框**：相机型号、镜头、光圈、快门、ISO、焦距、日期。
2. **Logo / 签名边框**：文字品牌、签名、自定义图片标识。
3. **胶片边框**：胶片孔、暗房、颗粒、底片风格。
4. **拍立得边框**：大底边、标题、日期、手写感。
5. **极简留白**：大留白、细字体、画廊感。
6. **杂志封面**：标题、排版、期刊式信息。
7. **模糊背景边框**：用照片自身生成低饱和模糊背景。
8. **社媒比例边框**：1:1、4:5、3:4、9:16 等平台比例。
9. **拼图/多图边框**：未来可扩展，当前先预留。

### 1.2 画质策略判断

不能承诺“JPEG 绝对无损”。只要重新编码成 JPEG，就存在压缩过程。可做到的是：

1. 默认不缩放原图主体区域。
2. 导出时重新用原始像素渲染，而不是用预览图放大。
3. JPEG 默认质量 95，可滑动选择更高或更低。
4. 大图导出时显示完整进度。
5. 保留必要 EXIF，默认移除 GPS 等隐私字段。
6. PNG 可作为带边框成片的无损输出，文件体积通常大于 JPEG。

### 1.3 资料来源

- [光影边框APP - App Store](https://apps.apple.com/cn/app/%E5%85%89%E5%BD%B1%E8%BE%B9%E6%A1%86app/id6446897199?l=en-GB)
- [光影边框 Android 信息 - APKPure](https://apkpure.net/guang-ying-bian-kuang/com.dengziwl.bk)
- [光影边框 3.2.7 更新信息 - APKPure 中文页](https://apkpure.com/cn/guang-ying-bian-kuang/com.dengziwl.bk/download)
- [光影印记 - App Store](https://apps.apple.com/cn/app/%E5%85%89%E5%BD%B1%E8%BE%B9%E6%A1%86%E5%A4%A7%E5%B8%88/id6745937404)
- [FrameBooth](https://framebooth.app/zh)
- [PixFrame - App Store](https://apps.apple.com/us/app/pixframe-%E7%85%A7%E7%89%87%E5%8A%A0%E8%BE%B9%E6%A1%86%E6%B0%B4%E5%8D%B0-%E6%8B%BC%E5%9B%BE/id6748721755?l=zh-Hans-CN)
- [Android Bitmap.CompressFormat](https://developer.android.com/reference/android/graphics/Bitmap.CompressFormat)
- [Android ImageDecoder](https://developer.android.com/reference/android/graphics/ImageDecoder)
- [AndroidX ExifInterface](https://developer.android.com/reference/androidx/exifinterface/media/ExifInterface)
- [Android Photo Picker / MediaStore](https://developer.android.com/training/data-storage/shared/media)
- [Android WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager/?hl=EN)
- [Compose Animation](https://developer.android.com/develop/ui/compose/animation/introduction)
- [阿里云 OSS 官方文档](https://help.aliyun.com/zh/oss/)
- [Spring Framework Error Responses / ProblemDetail](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html)
- [Spring Boot Actuator Endpoints](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html)
- [Spring Boot Logging](https://docs.spring.io/spring-boot/reference/features/logging.html)
- [Spring Security OAuth2 Resource Server JWT](https://docs.spring.io/spring-security/reference/6.5/servlet/oauth2/resource-server/jwt.html)
- [MySQL JSON Data Type](https://dev.mysql.com/doc/refman/en/json.html)
- [MySQL CREATE INDEX](https://dev.mysql.com/doc/refman/8.4/en/create-index.html)

---

## 2. 产品定位

### 2.1 一句话定位

**人间留影铺**是一款面向摄影爱好者和普通影像记录者的摄影生态 App，以“优雅边框呈现照片”为核心，逐步扩展社区、学习、创作者、会员和未来修图能力。

### 2.2 当前核心目标

1. 给照片添加优美边框，支持多风格模板。
2. 支持 JPEG、PNG 输入。
3. 输出支持 JPEG、PNG；JPEG 质量可滑动选择，默认 95。
4. 一次最多处理 10 张图片。
5. 可以对批量图片一键同步同一套模板和参数。
6. 编辑参数尽量使用滑块，预览要流畅、实时、优雅。
7. 导出时必须有弹窗和进度条。
8. 若导出期间不允许退出，要明确提示用户。
9. 社区可分享今日拍到、交流内容、图片和视频。
10. 互学栏目承载摄影学习资料。
11. 个人中心展示用户内容、收藏、点赞、互学发布、未来创作者能力。
12. 后台能以傻瓜式方式管理模板、热门模板、社区、互学、用户、审核。

### 2.3 产品原则

1. **照片是主角**：界面低饱和、克制，避免高饱和和廉价装饰。
2. **模板即能力**：后台配置越强，App 后续迭代越轻。
3. **大图友好**：几十 MB 图片也要有明确进度和安全处理。
4. **默认高质量**：导出质量默认 95，不主动破坏原图主体。
5. **开发低摩擦**：开发期可自动注入开发用户，但系统仍然有用户身份概念。
6. **生产级设计**：异常码、日志、权限、并发、缓存、审核、审计都从第一版考虑。
7. **生态预留**：会员、收费、创作者、自定义模板、修图能力都留字段和接口空间。

### 2.4 当前不做

1. 不做完整修图功能，但保留入口和数据结构。
2. 不做支付闭环，但保留会员/权益/价格字段。
3. 不做用户自定义模板公开发布，但用户主页保留未来展示区。
4. 不做社区草稿和个人中心草稿。
5. 不做即时聊天。
6. 不做完整视频编辑，只做社区视频上传、展示和时长限制。

---

## 3. 用户与角色

### 3.1 App 用户身份规则

正常模式：

1. 用户没有有效身份时，不允许进入 App 主页。
2. 未登录用户进入启动页/登录页。
3. 正式登录采用手机号验证码。
4. 验证码登录成功后签发访问 token 和刷新 token。
5. 退出登录后清理本地 token、用户缓存和敏感配置。

开发模式：

1. 可以自动注入 `dev-user`，免手动输入账号密码。
2. 虽然免手动登录，但请求和数据仍然带用户身份。
3. 生产环境必须禁止开发用户绕过。

### 3.2 App 用户类型

1. **普通用户**
   - 使用留影工具。
   - 收藏模板。
   - 保存魔药。
   - 发布社区帖子。
   - 评论、点赞、收藏帖子。
   - 浏览互学内容。
   - 给其他用户进行原力升级。

2. **精英用户**
   - 拥有普通用户能力。
   - 可以编辑并提交互学内容。
   - 提交后进入后台审核。
   - 审核通过后展示在互学栏目。

3. **创作者用户（未来预留）**
   - 可展示自定义边框主题。
   - 可申请发布模板。
   - 可拥有创作者主页。
   - 可参与模板收益分成。
   - 可发布系列课程或摄影专题。

4. **会员用户（未来预留）**
   - 可上传社区原图。
   - 可使用高级模板。
   - 可更高质量导出或更高批量上限。
   - 可享受云同步、素材包等权益。

### 3.3 后台角色

1. **超级管理员**
   - 所有权限。

2. **模板运营**
   - 管理模板、热门模板、分类、资源。

3. **社区运营**
   - 管理帖子、评论、视频、举报、活动流。

4. **互学编辑**
   - 管理互学分类、文章、审核、推荐、统计。

5. **用户运营**
   - 管理用户、精英用户、创作者状态、封禁/禁言。

6. **财务/会员运营（未来）**
   - 查看会员、权益、订单、付费模板。

7. **观察员**
   - 只读。

---

## 4. 总体架构

### 4.1 推荐目录

```text
photo_frame2/
  android-app/                 # Kotlin + Jetpack Compose
  admin-web/                   # React + TypeScript
  backend/                     # JDK 17 + Spring Boot
  docs/                        # 产品/架构/接口/数据库文档
  deploy/                      # Docker Compose/Nginx/环境配置
  scripts/                     # 开发辅助脚本
```

### 4.2 技术选型

#### Android

1. Kotlin。
2. Jetpack Compose + Material 3。
3. Navigation Compose。
4. ViewModel + Kotlin Coroutines + Flow。
5. Hilt。
6. Retrofit + OkHttp。
7. Kotlinx Serialization。
8. Room：本地魔药、模板缓存、导出记录。
9. DataStore：用户偏好和开发配置。
10. Photo Picker / MediaStore：导入和保存。
11. ImageDecoder：JPEG/PNG 解码。
12. AndroidX ExifInterface：EXIF 读取和写入。
13. WorkManager + ForegroundInfo：导出任务和进度。
14. Coil：社区图片、互学封面、模板封面展示。
15. Timber：开发日志。

#### 后台管理

1. React。
2. TypeScript。
3. Vite。
4. Ant Design。
5. TanStack Query。
6. Zustand。
7. React Router。
8. ECharts。
9. Canvas/SVG 模板预览器。
10. TipTap 或 MDX/Markdown 编辑器：互学文章编辑。

#### 后端

1. JDK 17。
2. Spring Boot 3.5.x。
3. Spring Web。
4. Spring Validation。
5. Spring Security，开发期 profile 下允许自动身份。
6. MyBatis-Plus。
7. Flyway。
8. MySQL 8.4 LTS。
9. Redis。
10. 阿里云 OSS 对象存储。
11. Spring Boot Actuator。
12. Micrometer。
13. OpenAPI/Swagger。
14. Logback JSON 结构化日志。

### 4.3 架构图

```mermaid
flowchart LR
  A["Android App<br/>Kotlin + Compose"] --> B["Spring Boot API"]
  C["Admin Web<br/>React"] --> B
  B --> D["MySQL<br/>业务数据"]
  B --> E["Redis<br/>缓存/限流/热门"]
  B --> F["Object Storage<br/>图片/视频/模板资源"]
  B --> G["Monitoring<br/>Actuator/Metrics/Logs"]
  A --> H["Local Render Engine<br/>Skia/Canvas"]
```

### 4.4 工程规范与环境

环境：

1. `local`：本机开发，可自动用户和开发管理员。
2. `dev`：联调环境，连接测试 MySQL、Redis、阿里云 OSS 测试 Bucket。
3. `test`：测试环境，数据可定期重置。
4. `prod`：生产环境，禁止开发绕过登录。

配置：

1. 后端使用 Spring Profile 区分环境。
2. 敏感配置只放环境变量或密钥管理服务，不提交到代码库。
3. Android 使用 build flavor 区分开发、测试、生产 API。
4. 后台管理使用 `.env.local`、`.env.production` 区分环境。

代码规范：

1. Android 使用 ktlint 或 detekt。
2. React 使用 ESLint + Prettier。
3. 后端使用 Checkstyle 或 Spotless。
4. 所有接口字段使用明确命名，不使用含糊缩写。
5. 所有数据库迁移通过 Flyway，不手工改生产库结构。

CI/CD：

1. 每次提交至少跑后端单元测试、前端 lint、Android 编译检查。
2. 主分支合并后自动构建 Docker 镜像。
3. 生产发布必须带版本号、迁移脚本和回滚说明。
4. Android 版本发布记录需要记录模板协议版本兼容性。

### 4.5 站内搜索策略

首期：

1. 模板搜索使用 MySQL 普通索引 + 关键词匹配。
2. 互学文章标题/摘要使用 MySQL FULLTEXT。
3. 用户昵称搜索使用前缀匹配。
4. 社区帖子正文搜索仅后台管理开放，App 端先不做复杂全文搜索。

后期：

1. 当内容量增长到 MySQL FULLTEXT 难以满足时，引入 Elasticsearch、OpenSearch 或 Meilisearch。
2. 搜索服务需支持中文分词、拼音、标签、热词和同义词。
3. 后台需要提供搜索热词统计和无结果词统计。

---

## 5. Android App 信息架构

### 5.1 底部导航

底部导航固定四个大类：

1. **留影**
2. **社区**
3. **互学**
4. **我的**

不再单独设置“模板”一级导航，模板全部归入留影。

### 5.2 留影

留影是核心工具区，也是模板浏览入口。

页面结构建议：

1. 顶部：
   - 搜索框：搜索模板名、分类、标签。
   - 批量处理入口。
   - 最近导出入口。

2. 主体三个板块：
   - **热门模板**
   - **全部模板**
   - **我的收藏**

3. 模板卡片：
   - 后台配置的效果图。
   - 模板名称。
   - 分类标签。
   - 收藏按钮。
   - 是否会员/高级模板标识预留。

4. 点击模板：
   - 进入编辑页面。
   - 初始为空画布。
   - 右上角显示“导入”按钮。
   - 用户点击导入后选择 JPEG、PNG 图片。

5. 批量处理：
   - 在编辑页面支持继续导入更多图片。
   - 一次最多 10 张。

### 5.3 模板列表规则

热门模板：

1. 后台可设置展示策略：
   - 自动热度。
   - 管理员手动选择。
   - 手动置顶 + 自动补位。
2. 自动热度计算参考：
   - 使用次数。
   - 收藏数。
   - 最近 7 天使用次数。
   - 导出成功次数。
   - 点击率。
3. 热门模板应缓存，避免每次实时大查询。

全部模板：

1. 分类展示。
2. 支持搜索。
3. 支持排序：
   - 最新。
   - 最热。
   - 收藏最多。
   - 经典。
4. 支持筛选：
   - 胶片。
   - 极简。
   - 参数。
   - 拍立得。
   - 杂志。
   - 签名。
   - 模糊背景。
   - 社媒比例。

我的收藏：

1. 展示用户收藏的模板。
2. 支持取消收藏。
3. 支持最近使用排序。

### 5.4 编辑页面

入口：点击任意模板后进入。

初始状态：

1. 模板已选中。
2. 画布为空。
3. 右上角“导入”按钮突出。
4. 页面提示不要冗长，只保留必要空状态。

导入支持：

1. JPEG / JPG。
2. PNG。

顶部操作：

1. 返回。
2. 当前图片序号，例如 `2/10`。
3. 撤销。
4. 重做。
5. 导入。
6. 导出。

中部：

1. 高质量预览区。
2. 支持缩放查看。
3. 支持横图、竖图、方图自适应。
4. 大图预览使用代理图，最终导出再用原始像素。

底部工具面板：

1. 模板参数。
2. 图片列表。
3. 魔药。
4. 导出设置。

### 5.5 参数调节

能用滑块的都用滑块。

滑块参数：

1. 外边距。
2. 内边距。
3. 上边距。
4. 下边距。
5. 左右边距。
6. 圆角。
7. 背景模糊。
8. 纹理强度。
9. 阴影强度。
10. 字体大小。
11. 行距。
12. 字重。
13. 图标大小。
14. Logo/用户导入图大小。
15. 元素间距。
16. 照片缩放，默认锁定 100%。
17. 输出 JPEG 质量，默认 95。

非滑块控件：

1. 颜色使用色板和取色器。
2. 对齐方式使用图标按钮。
3. 是否展示 EXIF 使用开关。
4. 字体选择使用底部弹窗。
5. 比例选择使用分段按钮。
6. 魔药保存使用命名弹窗。

实时预览要求：

1. 滑块拖动时预览跟手。
2. 拖动时使用低成本预览路径。
3. 手指松开后刷新更清晰预览。
4. 参数保存防抖 300ms。
5. 切换模板有轻量过渡动画。
6. 导出过程不能卡住 UI。

### 5.6 魔药

“魔药”是用户保存的一套模板处理参数，是后续复用和批量同步的核心对象。

魔药包含：

1. 模板 ID。
2. 模板版本。
3. 所有可调参数。
4. 用户自定义文字。
5. 是否隐藏 EXIF。
6. 输出格式设置。
7. JPEG 质量设置。
8. PNG 输出设置。
9. 创建时间。
10. 最近使用时间。

魔药能力：

1. 保存当前处理。
2. 重命名。
3. 应用到当前图片。
4. 一键同步到全部图片。
5. 删除。
6. 未来云同步预留。
7. 未来收费魔药/创作者魔药预留。

不提供草稿功能：

1. 不在个人中心显示草稿。
2. 社区发帖失败不保留草稿。
3. 魔药不是草稿，它是可复用处理方案。

### 5.7 批量处理

规则：

1. 一次最多 10 张。
2. 支持 JPEG、PNG 混合导入。
3. 支持一键同步模板和参数到全部图片。
4. 单张可独立微调。
5. 已独立微调的图片要显示“已单独调整”标识。
6. 导出时弹窗展示总进度。
7. 单张失败不影响其他图片继续导出。
8. 支持失败后重试。

批量导出状态：

```text
等待 -> 读取信息 -> 解码 -> 渲染 -> 输出编码/原图复制 -> 保存 -> 完成
                                      |-> 失败
                                      |-> 用户取消
```

进度分配：

1. 读取信息：5%
2. 解码：20%
3. 渲染：40%
4. 输出编码/原图复制：25%
5. 保存：10%

导出弹窗：

1. 总进度条。
2. 当前图片进度。
3. 当前步骤文本。
4. 已成功/失败数量。
5. 取消按钮。
6. 如果当前阶段不允许退出，显示：“正在写入文件，暂时不能退出，请稍候。”

并发：

1. 默认并发 1。
2. 内存充足时可并发 2。
3. 不允许 10 张同时解码。
4. 大图默认串行处理。

### 5.8 导出格式与质量

本期输出支持：

1. JPEG：默认格式，兼容好，质量滑块默认 95。
2. PNG：带边框成片的无损输出，文件更大，适合保存和二次处理。

JPEG 设置方式：

1. 编辑器导出设置里提供滑块。
2. 范围建议：70-100。
3. 默认：95。
4. 滑块标注：
   - 70：体积优先。
   - 85：分享均衡。
   - 95：推荐高质量。
   - 100：最高质量，文件更大。

文案提示：

1. JPEG 100 仍然不是数学无损。
2. 高质量会增加文件体积和处理时间。
3. PNG 是成片无损输出，文件体积通常更大。

### 5.9 大图处理

大图场景：

1. 单张照片几十 MB。
2. 高像素手机照片 48MP/100MP。
3. 高分辨率 PNG 可能更大且解码慢。

处理策略：

1. 导入时先只读尺寸、格式、EXIF，不立刻完整解码。
2. 预览生成缩略代理图。
3. 导出时再解码原图。
4. 对超过阈值的图片提示进入“高质量安全模式”。
5. 高质量安全模式降低并发，增加中间进度提示。
6. 解码失败时给出明确提示，而不是崩溃。
7. 存储空间不足时在编码前提醒。

Android 原生效率点：

1. JPEG/PNG 使用 ImageDecoder 或 BitmapFactory 走系统解码。
2. 预览使用 Compose Canvas 和硬件加速。
3. 导出使用 Android Canvas/Skia 软件画布，保证像素可控。
4. 使用 WorkManager 前台任务展示系统级进度。
5. 使用 ContentResolver 流式读取，避免一次读入整个文件。
6. 使用 limitedParallelism 控制导出并发。
7. 用 MediaStore 写入相册，符合 Android 存储规范。

---

## 6. 社区模块

### 6.1 社区定位

社区用于分享今日拍到、交流拍摄、展示边框成片。

### 6.2 信息流

社区包含：

1. **推荐流**
2. **最新流**
3. **关注流**
4. **主题活动流**，本期只留入口和数据结构，后续开发。

### 6.3 发帖规则

内容类型：

1. 文字。
2. 图片。
3. 视频。
4. 图片 + 文字。
5. 视频 + 文字。

图片规则：

1. 一次最多 9 张。
2. 单张图片当前不超过 50MB。
3. 默认上传展示图，不上传原图。
4. 保留“上传原图”扩展字段。
5. 未来可设置仅会员能上传原图。

视频规则：

1. 时长不超过 2 分钟。
2. 上传前读取时长。
3. 生成封面。
4. 后端再次校验时长和大小。
5. 视频转码能力后续预留，首期可先存储原视频和封面。

帖子状态：

1. `PUBLISHED`
2. `HIDDEN`
3. `DELETED`
4. `PENDING_REVIEW`
5. `REJECTED`

### 6.4 互动

帖子互动：

1. 点赞。
2. 收藏。
3. 评论。
4. 举报。
5. 分享预留。

评论互动：

1. 评论。
2. 评论点赞。
3. 评论举报。
4. 删除自己的评论。

用户互动：

1. 关注。
2. 取消关注。
3. 举报用户。
4. 原力升级。

### 6.5 用户主页

点击头像进入用户主页。

展示：

1. 头像。
2. 昵称。
3. 简介。
4. 关注按钮。
5. 原力等级。
6. 原力点总数。
7. 发布过的帖子。
8. 发布过的互学内容。
9. 未来用户自定义边框主题展示区。
10. 创作者身份标识预留。
11. 会员身份标识预留。

### 6.6 原力升级

原力升级是用户主页上的用户级支持行为，不等同于帖子点赞。

规则：

1. 每个用户每周可以给同一用户进行 1 次原力升级。
2. 每次原力升级产生 1 个原力点。
3. 原力点永久累计。
4. 原力点可用于等级展示。
5. 不能给自己原力升级。
6. 被封禁用户不能获得原力点。

等级：

| 等级 | 原力点范围 |
|---:|---:|
| 1 | 0-9 |
| 2 | 10-99 |
| 3 | 100-499 |
| 4 | 500-999 |
| 5 | 1000-1999 |
| 6 | 2000-4999 |
| 7 | 5000-9999 |
| 8 | 10000-99999 |
| 9 | 100000+ |

未来预留：

1. 更高等级。
2. 原力徽章。
3. 原力排行榜。
4. 创作者权益关联。

### 6.7 举报

可举报对象：

1. 帖子。
2. 评论。
3. 用户。
4. 互学内容。

举报原因：

1. 垃圾广告。
2. 侵权。
3. 不友善。
4. 色情低俗。
5. 政治/违法风险。
6. 其他。

后台处理：

1. 隐藏内容。
2. 删除内容。
3. 驳回举报。
4. 禁言用户。
5. 封禁用户。
6. 添加处理备注。

---

## 7. 互学栏目

### 7.1 定位

互学是摄影学习资料栏目，承载教程、经验、器材知识、构图、后期思路、拍摄案例解析等内容。

### 7.2 入口位置

底部导航第三个：**互学**。

### 7.3 内容来源

1. 后台管理员发布。
2. 精英用户编辑并提交。
3. 精英用户提交后必须后台审核。
4. 审核通过后展示。
5. 审核拒绝后返回原因。

### 7.4 内容形态

1. 图文文章。
2. Markdown/富文本。
3. 图片示例。
4. 视频教程预留。
5. 系列课程预留。
6. 付费内容预留。
7. 会员专享预留。

### 7.5 分类建议

一级分类：

1. 新手入门。
2. 构图。
3. 光影。
4. 色彩。
5. 人像。
6. 风光。
7. 街拍。
8. 静物。
9. 手机摄影。
10. 器材。
11. 后期思路。
12. 边框与呈现。

每篇内容字段：

1. 标题。
2. 摘要。
3. 封面。
4. 分类。
5. 标签。
6. 作者。
7. 难度：入门/进阶/高级。
8. 预计阅读时间。
9. 正文。
10. 审核状态。
11. 是否热门。
12. 是否推荐。
13. 是否会员内容预留。
14. 是否付费内容预留。

### 7.6 展示方式

推荐界面结构：

1. 顶部搜索。
2. 横向分类胶囊。
3. 折叠榜单区：
   - 热门区。
   - 高赞区。
   - 收藏区。
4. 推荐文章流。
5. 最新文章流。

折叠收纳：

1. 热门/高赞/收藏默认显示各 3 条。
2. 点击展开显示更多。
3. 展开/收起使用柔和动画。
4. 分类切换时保留当前榜单位置。

比单纯折叠更好的显示方式：

1. 顶部“榜单抽屉”。
2. 三个榜单用 Tab 切换。
3. 常规内容流保持干净。
4. 用户滑到一定位置后榜单收起，减少遮挡。

### 7.7 数据统计

统计指标：

1. 浏览量。
2. 点赞量。
3. 收藏量。
4. 评论量预留。
5. 分享量预留。
6. 完读率预留。
7. 平均阅读时长预留。

榜单规则：

1. 热门区：浏览量、近期增量、互动综合分。
2. 高赞区：点赞量。
3. 收藏区：收藏量。

热门分示例：

```text
hotScore = recentViews * 0.5 + likes * 2 + favorites * 3 + comments * 1.5
```

后台可配置权重。

### 7.8 互学审核

精英用户提交流程：

```text
编辑 -> 提交审核 -> 后台审核 -> 通过发布 / 驳回修改
```

后台审核项：

1. 标题是否规范。
2. 分类是否正确。
3. 图片是否合规。
4. 内容是否侵权。
5. 是否适合公开展示。
6. 是否推荐。
7. 是否进入榜单候选。

---

## 8. 我的

### 8.1 个人中心首页

展示：

1. 头像。
2. 昵称。
3. 简介。
4. 会员状态预留。
5. 创作者状态预留。
6. 精英用户标识。
7. 原力等级。
8. 原力点。
9. 关注数。
10. 粉丝数。

### 8.2 内容入口

必须包含：

1. 我发布的帖子。
2. 我收藏的帖子。
3. 我点赞过的帖子。
4. 我收藏的模板。
5. 我的魔药。
6. 我的互学内容。
7. 我收藏的互学内容。
8. 导出记录。
9. 设置。

不包含：

1. 草稿入口。
2. 草稿箱。

### 8.3 设置

设置项：

1. 默认 JPEG 质量，滑块，默认 95。
2. 默认是否保留 EXIF。
3. 默认是否移除 GPS。
4. 默认批量同步策略。
5. 缓存清理。
6. 大图安全模式。
7. API 环境，开发模式可见。
8. 关于应用。
9. 隐私和协议。

---

## 9. 模板系统重点设计

### 9.1 目标

模板编辑器必须是后台傻瓜式可操作能力的核心。管理员不应修改代码就能创建新边框。

目标：

1. 可视化创建模板。
2. 可配置模板效果图、名字、分类、标签。
3. 可配置用户可调参数。
4. 可实时预览横图、竖图、方图效果。
5. 可发布新版本。
6. 可下架。
7. 可设置热门策略。
8. 可设置会员/付费预留字段。
9. 第一阶段即按完整设计器建设，运营人员通过画布、图层、属性面板完成模板设计，不依赖代码改动。

### 9.2 模板类型

首批内置可视化模板基底：

1. 极简留白。
2. 黑边画廊。
3. 参数水印。
4. Logo/签名文字。
5. 拍立得。
6. 胶片孔。
7. 电影宽幅。
8. 模糊背景。
9. 杂志封面。
10. 明信片。
11. 旅行手账。
12. 黑白经典。
13. 社媒 4:5。
14. 方形展示。
15. 竖版长图。

### 9.3 后台模板编辑器能力

完整设计器布局：

1. 顶部工具栏：
   - 保存。
   - 撤销。
   - 重做。
   - 预览。
   - 发布。
   - 缩放比例。
   - 对齐工具。
   - 导入资源。
2. 左侧资源与组件栏：
   - 背景。
   - 照片占位层。
   - 文字。
   - EXIF 字段。
   - 线条。
   - 几何图形。
   - 胶片孔。
   - 拍立得底边。
   - 用户导入图占位。
   - 纹理素材。
3. 中央画布：
   - 拖拽摆放。
   - 缩放。
   - 平移。
   - 标尺。
   - 参考线。
   - 吸附对齐。
   - 安全区。
   - 横图/竖图/方图预览切换。
4. 右侧属性面板：
   - 位置。
   - 尺寸。
   - 颜色。
   - 字体。
   - 间距。
   - 阴影。
   - 圆角。
   - 可调参数开关。
   - 参数范围。
   - 响应式规则。
5. 底部图层面板：
   - 图层排序。
   - 图层锁定。
   - 图层隐藏。
   - 图层重命名。
   - 图层复制。
   - 图层分组。

完整设计器交互：

1. 支持拖拽移动元素。
2. 支持键盘方向键微调。
3. 支持多选、对齐、等距分布。
4. 支持复制/粘贴图层。
5. 支持撤销/重做历史。
6. 支持画布缩放和平移。
7. 支持元素吸附到照片边缘、画布中心和参考线。
8. 支持模板版本对比。
9. 支持实时生成 App 端模板 JSON。
10. 支持 JSON 高级模式，但默认隐藏给普通运营。

基础信息：

1. 模板名称。
2. 模板编码。
3. 分类。
4. 标签。
5. 简介。
6. 效果图。
7. 列表封面。
8. 状态。
9. 最低 App 版本。
10. 是否会员模板预留。
11. 价格字段预留。

画布能力：

1. 扩展画布。
2. 固定比例画布。
3. 原比例画布。
4. 背景纯色。
5. 背景渐变。
6. 背景纹理。
7. 背景模糊。
8. 背景取图主色。
9. 背景噪点。
10. 纸张质感。

照片层：

1. 原始像素模式。
2. 等比适配。
3. 填充裁切，需明确标记会裁切。
4. 圆角。
5. 阴影。
6. 描边。
7. 内阴影预留。
8. 遮罩预留。

边框层：

1. 外边距。
2. 内边距。
3. 多层边框。
4. 细线框。
5. 粗黑框。
6. 胶片孔。
7. 拍立得底边。
8. 电影黑边。
9. 明信片边纹。
10. 角标。

文字层：

1. 静态文本。
2. 用户自定义标题。
3. 用户签名。
4. EXIF 字段。
5. 日期。
6. 地点预留。
7. 字体。
8. 字号。
9. 字重。
10. 字色。
11. 对齐。
12. 行距。
13. 最大行数。
14. 缺失字段兜底文本。

图形层：

1. 线条。
2. 分割线。
3. 圆点。
4. 简单几何。
5. 印章样式预留。
6. 二维码预留。

用户导入图层：

1. 用户可导入个人 Logo/签名图。
2. 支持 PNG/JPEG。
3. 建议透明 PNG。
4. 提示用户不要导入无授权品牌 Logo。
5. 提示推荐尺寸，如 1024x1024 以内。
6. 提示过大图片会压缩预览。

可调参数暴露：

1. 哪些参数给 App 用户调。
2. 参数默认值。
3. 参数最小值。
4. 参数最大值。
5. 参数步进。
6. 控件类型：滑块、开关、颜色、分段按钮、选择器。
7. 参数分组。

自适应规则：

1. 横图规则。
2. 竖图规则。
3. 方图规则。
4. 大图规则。
5. 缺失 EXIF 规则。
6. 字体缺失规则。

预检：

1. JSON 结构校验。
2. 资源是否缺失。
3. 字体是否可用。
4. 效果图是否上传。
5. 三种方向预览是否成功。
6. 是否存在过大资源。
7. 是否包含未授权品牌资源提醒。

### 9.4 模板 JSON 示例

```json
{
  "schemaVersion": 2,
  "templateCode": "gallery-minimal-white-v1",
  "name": "素纸留白",
  "canvas": {
    "mode": "expand",
    "background": {
      "type": "solid",
      "color": "#F4F1EA"
    },
    "padding": {
      "left": { "default": 96, "min": 24, "max": 280, "control": "slider" },
      "right": { "default": 96, "min": 24, "max": 280, "control": "slider" },
      "top": { "default": 96, "min": 24, "max": 280, "control": "slider" },
      "bottom": { "default": 180, "min": 64, "max": 420, "control": "slider" }
    }
  },
  "photo": {
    "fit": "original_pixels",
    "cornerRadius": { "default": 0, "min": 0, "max": 48, "control": "slider" },
    "shadow": { "default": 0, "min": 0, "max": 80, "control": "slider" }
  },
  "elements": [
    {
      "id": "title",
      "type": "text",
      "text": "{{custom.title|default:人间留影}}",
      "position": { "anchor": "bottomLeft", "x": 96, "y": 96 },
      "style": {
        "fontFamily": "NotoSerifSC",
        "fontSize": { "default": 32, "min": 16, "max": 72, "control": "slider" },
        "fontWeight": 500,
        "color": "#292723"
      }
    },
    {
      "id": "exifLine",
      "type": "text",
      "text": "{{exif.camera}} · {{exif.lens}} · {{exif.aperture}} · {{exif.shutter}} · ISO {{exif.iso}}",
      "fallback": "Shot on {{exif.camera|default:Camera}}",
      "position": { "anchor": "bottomLeft", "x": 96, "y": 142 },
      "style": {
        "fontFamily": "Inter",
        "fontSize": { "default": 20, "min": 12, "max": 48, "control": "slider" },
        "fontWeight": 400,
        "color": "#6F6A61"
      }
    }
  ],
  "export": {
    "formats": ["JPEG", "PNG"],
    "defaultFormat": "JPEG",
    "jpegQuality": { "default": 95, "min": 70, "max": 100, "control": "slider" }
  }
}
```

### 9.5 品牌 Logo 与用户导入提示

暂不内置相机品牌 Logo。

替代方案：

1. 使用文字展示相机品牌和型号。
2. 用户可自行导入个人 Logo 或签名图。
3. App 给出提示：
   - 推荐透明 PNG。
   - 推荐边长 1024px 以内。
   - 请确保你拥有图片使用权。
   - 过大的图片会影响处理速度。

---

## 10. 后台管理

### 10.1 总体要求

后台管理要尽量傻瓜式：

1. 常见操作表单化。
2. 模板创建可视化。
3. 热门模板可一键切换策略。
4. 互学内容可富文本编辑。
5. 审核操作按钮明确。
6. 高危操作二次确认。
7. 不要求运营人员修改代码或 JSON。
8. JSON 高级模式只给技术管理员使用。

### 10.2 后台模块

1. 仪表盘。
2. 模板管理。
3. 热门模板管理。
4. 社区管理。
5. 评论管理。
6. 视频管理。
7. 举报中心。
8. 互学管理。
9. 互学审核。
10. 用户管理。
11. 精英用户管理。
12. 创作者预留管理。
13. 会员/收费预留管理。
14. 系统配置。
15. 数据统计中心。
16. 审计日志。

### 10.2.1 数据统计中心

后台管理必须把数据统计做成一等模块，而不是零散数字。推荐使用 Ant Design Pro 风格布局、Ant Design Icons 和 ECharts，做到图标美观、层级清楚、可筛选、可下钻。

全局筛选：

1. 时间范围：今日、昨日、近 7 天、近 30 天、自定义。
2. 平台：Android、后台、未来 iOS/Web 预留。
3. 用户类型：普通用户、精英用户、创作者、会员。
4. 内容类型：模板、社区、互学、视频、图片。
5. 分类：模板分类、互学分类、社区主题。

核心总览卡片：

1. 新增用户。
2. 活跃用户。
3. 留影导出次数。
4. 导出成功率。
5. 模板使用次数。
6. 模板收藏次数。
7. 社区发帖量。
8. 社区评论量。
9. 互学浏览量。
10. 互学收藏量。
11. 举报待处理数。
12. 系统错误数。

图表类型：

1. 趋势折线图：用户增长、导出次数、发帖量、互学浏览量。
2. 柱状图：模板分类使用量、互学分类浏览量。
3. 饼图/环图：输入图片格式占比、导出格式占比、用户类型占比。
4. 漏斗图：模板曝光 -> 点击 -> 导入图片 -> 导出成功。
5. 排行榜：热门模板、热门作者、热门互学、举报最多内容。
6. 热力图：小时级活跃分布。
7. 表格：慢接口、错误码排行、审核处理记录。

模板统计：

1. 曝光量。
2. 点击量。
3. 收藏量。
4. 使用量。
5. 导出成功量。
6. 导出失败量。
7. 热门分。
8. 最近 7 天趋势。
9. 使用该模板的社区帖子数。
10. 会员模板转化字段预留。

留影与导出统计：

1. 输入格式分布：JPEG、PNG。
2. 输出格式分布：JPEG、PNG。
3. JPEG 质量选择分布。
4. 平均导出耗时。
5. 大图安全模式触发次数。
6. 导出失败错误码排行。
7. OOM 或内存风险次数。

社区统计：

1. 发帖数。
2. 图片帖子数。
3. 视频帖子数。
4. 图片上传总量。
5. 视频上传总量。
6. 点赞量。
7. 收藏量。
8. 评论量。
9. 举报量。
10. 关注关系新增量。
11. 原力升级次数。

互学统计：

1. 内容总数。
2. 新增内容数。
3. 精英用户投稿数。
4. 审核通过率。
5. 浏览量。
6. 点赞量。
7. 收藏量。
8. 完读率预留。
9. 平均阅读时长预留。
10. 分类表现。

用户统计：

1. 新增用户。
2. 活跃用户。
3. 精英用户数量。
4. 创作者数量预留。
5. 会员数量预留。
6. 原力等级分布。
7. 留存率预留。
8. 封禁/禁言数量。

运营要求：

1. 每张图表有清楚标题、指标解释和更新时间。
2. 所有统计表支持导出 CSV。
3. 核心图表支持点击下钻到明细列表。
4. 异常波动用颜色和图标提示。
5. 统计口径写在后台帮助说明里。

### 10.3 模板管理

功能：

1. 新建模板。
2. 编辑模板。
3. 复制模板。
4. 上传效果图。
5. 上传资源。
6. 配置分类。
7. 配置用户可调参数。
8. 三方向预览。
9. 发布。
10. 下架。
11. 设置会员模板预留。
12. 查看使用统计。

热门模板管理：

1. 自动热度。
2. 手动精选。
3. 手动置顶。
4. 自动补位。
5. 热门分权重配置。
6. 实时预览 App 展示结果。

### 10.4 社区管理

帖子管理：

1. 图片帖子。
2. 视频帖子。
3. 推荐流权重。
4. 最新流只读排序。
5. 关注流无需人工管理。
6. 主题活动流预留。
7. 隐藏。
8. 删除。
9. 恢复。
10. 查看举报。

评论管理：

1. 搜索。
2. 查看上下文。
3. 隐藏。
4. 删除。
5. 处理举报。

用户举报：

1. 查看被举报用户主页。
2. 查看举报记录。
3. 禁言。
4. 封禁。
5. 驳回。

### 10.5 互学管理

管理员能力：

1. 新建文章。
2. 编辑文章。
3. 发布文章。
4. 下架文章。
5. 设置推荐。
6. 设置分类。
7. 设置标签。
8. 查看统计。
9. 设置会员内容预留。
10. 设置付费内容预留。

精英用户投稿审核：

1. 审核列表。
2. 预览文章。
3. 修改分类。
4. 修改封面。
5. 通过。
6. 驳回并填写原因。
7. 设为推荐。

统计：

1. 浏览量。
2. 点赞量。
3. 收藏量。
4. 热门分。
5. 作者贡献。
6. 分类表现。

### 10.6 用户管理

功能：

1. 用户列表。
2. 用户详情。
3. 关注/粉丝数据。
4. 原力等级和原力点。
5. 发布帖子。
6. 发布互学内容。
7. 收藏记录。
8. 点赞记录。
9. 精英用户状态。
10. 创作者状态预留。
11. 会员状态预留。
12. 禁言。
13. 封禁。
14. 恢复。
15. 管理备注。

### 10.7 系统配置管理

后台应提供可视化配置页面，避免开发阶段和运营阶段频繁改代码。

配置项：

1. 单次留影批量处理上限，默认 10。
2. 社区单次发图上限，默认 9。
3. 社区单图大小上限，默认 50MB。
4. 社区视频时长上限，默认 2 分钟。
5. JPEG 默认质量，默认 95。
6. 是否开放 PNG 输出。
7. 是否开放社区原图上传。
8. 会员原图上传开关预留。
9. 互学投稿开关。
10. 精英用户投稿日限额。
11. 热门模板权重。
12. 互学热门分权重。
13. 内容审核开关。
14. 公告配置。
15. App 最低可用版本。
16. App 推荐升级版本。

要求：

1. 每个配置项有说明、默认值、当前值、修改人、修改时间。
2. 修改配置写审计日志。
3. 影响客户端的配置进入 `/api/v1/bootstrap`。
4. 高风险配置需二次确认。

### 10.8 通知管理

功能：

1. 查看站内通知发送记录。
2. 按用户、类型、时间筛选。
3. 手动发送公告通知。
4. 失败通知可重试。
5. 后续预留 Push、短信、邮件通道。

---

## 11. 后端接口设计

### 11.1 统一响应

成功：

```json
{
  "success": true,
  "code": "RJLP-0000",
  "message": "OK",
  "traceId": "01JZ...",
  "data": {}
}
```

失败：

```json
{
  "success": false,
  "code": "RJLP-TEMPLATE-3004",
  "message": "模板版本不存在或已下架",
  "traceId": "01JZ...",
  "details": {}
}
```

### 11.2 App API

启动：

```http
GET /api/v1/bootstrap
```

认证：

```http
POST /api/v1/auth/sms/send
POST /api/v1/auth/sms/login
POST /api/v1/auth/token/refresh
POST /api/v1/auth/logout
GET /api/v1/auth/session
```

验证码规则：

1. 手机号格式后端二次校验。
2. 同一手机号 60 秒内只能发送 1 次。
3. 同一手机号每天发送次数默认不超过 10 次，后台可配置。
4. 同一 IP 每小时发送次数默认不超过 30 次。
5. 验证码有效期默认 5 分钟。
6. 验证码最多尝试 5 次，超过后失效。
7. 验证码只保存哈希，不保存明文。
8. 登录成功后删除或标记验证码已使用。
9. 开发环境可启用固定验证码，生产环境禁止。

模板：

```http
GET /api/v1/templates/hot
GET /api/v1/templates?category=&keyword=&sort=&page=&size=
GET /api/v1/templates/favorites
GET /api/v1/templates/{templateId}
POST /api/v1/templates/{templateId}/favorite
DELETE /api/v1/templates/{templateId}/favorite
POST /api/v1/templates/{templateId}/usage
```

魔药：

```http
GET /api/v1/potions
POST /api/v1/potions
PUT /api/v1/potions/{potionId}
DELETE /api/v1/potions/{potionId}
```

社区：

```http
GET /api/v1/feed/recommend
GET /api/v1/feed/latest
GET /api/v1/feed/following
GET /api/v1/feed/topics
POST /api/v1/posts
GET /api/v1/posts/{postId}
DELETE /api/v1/posts/{postId}
POST /api/v1/posts/{postId}/like
DELETE /api/v1/posts/{postId}/like
POST /api/v1/posts/{postId}/favorite
DELETE /api/v1/posts/{postId}/favorite
GET /api/v1/posts/{postId}/comments
POST /api/v1/posts/{postId}/comments
DELETE /api/v1/comments/{commentId}
POST /api/v1/reports
```

用户主页：

```http
GET /api/v1/users/{userId}/profile
GET /api/v1/users/{userId}/posts
GET /api/v1/users/{userId}/learning-articles
POST /api/v1/users/{userId}/follow
DELETE /api/v1/users/{userId}/follow
POST /api/v1/users/{userId}/force-upgrade
```

互学：

```http
GET /api/v1/learning/categories
GET /api/v1/learning/articles?category=&keyword=&sort=&page=&size=
GET /api/v1/learning/articles/hot
GET /api/v1/learning/articles/liked
GET /api/v1/learning/articles/favorited
GET /api/v1/learning/articles/{articleId}
POST /api/v1/learning/articles/{articleId}/view
POST /api/v1/learning/articles/{articleId}/like
DELETE /api/v1/learning/articles/{articleId}/like
POST /api/v1/learning/articles/{articleId}/favorite
DELETE /api/v1/learning/articles/{articleId}/favorite
POST /api/v1/learning/articles/submissions
```

我的：

```http
GET /api/v1/me
PUT /api/v1/me/profile
GET /api/v1/me/posts
GET /api/v1/me/favorite-posts
GET /api/v1/me/liked-posts
GET /api/v1/me/favorite-templates
GET /api/v1/me/potions
GET /api/v1/me/learning-articles
GET /api/v1/me/favorite-learning-articles
GET /api/v1/me/export-records
```

导出统计：

```http
POST /api/v1/telemetry/export-events
```

通知：

```http
GET /api/v1/notifications
POST /api/v1/notifications/{notificationId}/read
POST /api/v1/notifications/read-all
```

上传：

```http
POST /api/v1/uploads/community-image
POST /api/v1/uploads/community-video
POST /api/v1/uploads/user-logo
POST /api/v1/uploads/prepare
POST /api/v1/uploads/{fileId}/complete
POST /api/v1/export-events
POST /api/v1/export-events/batch
```

### 11.3 Admin API

```http
POST /api/admin/v1/auth/login
POST /api/admin/v1/auth/logout
POST /api/admin/v1/auth/token/refresh
GET /api/admin/v1/auth/session

GET /api/admin/v1/dashboard
GET /api/admin/v1/statistics/overview
GET /api/admin/v1/statistics/templates
GET /api/admin/v1/statistics/exports
GET /api/admin/v1/statistics/community
GET /api/admin/v1/statistics/learning
GET /api/admin/v1/statistics/users
GET /api/admin/v1/statistics/errors
GET /api/admin/v1/statistics/export-csv
GET /api/admin/v1/export-events
GET /api/admin/v1/files

GET /api/admin/v1/templates
POST /api/admin/v1/templates
PUT /api/admin/v1/templates/{templateId}
POST /api/admin/v1/templates/{templateId}/publish
POST /api/admin/v1/templates/{templateId}/unpublish
POST /api/admin/v1/templates/{templateId}/preview

GET /api/admin/v1/templates/hot-config
PUT /api/admin/v1/templates/hot-config

GET /api/admin/v1/posts
POST /api/admin/v1/posts/{postId}/hide
POST /api/admin/v1/posts/{postId}/restore
DELETE /api/admin/v1/posts/{postId}

GET /api/admin/v1/comments
POST /api/admin/v1/comments/{commentId}/hide
DELETE /api/admin/v1/comments/{commentId}

GET /api/admin/v1/reports
POST /api/admin/v1/reports/{reportId}/handle

GET /api/admin/v1/learning/articles
POST /api/admin/v1/learning/articles
PUT /api/admin/v1/learning/articles/{articleId}
POST /api/admin/v1/learning/articles/{articleId}/publish
POST /api/admin/v1/learning/articles/{articleId}/unpublish
GET /api/admin/v1/learning/submissions
POST /api/admin/v1/learning/submissions/{submissionId}/approve
POST /api/admin/v1/learning/submissions/{submissionId}/reject
GET /api/admin/v1/learning/categories
POST /api/admin/v1/learning/categories
PUT /api/admin/v1/learning/categories/{categoryId}

GET /api/admin/v1/users
GET /api/admin/v1/users/{userId}
POST /api/admin/v1/users/{userId}/elite
POST /api/admin/v1/users/{userId}/creator
POST /api/admin/v1/users/{userId}/mute
POST /api/admin/v1/users/{userId}/ban
POST /api/admin/v1/users/{userId}/restore

GET /api/admin/v1/membership/plans
GET /api/admin/v1/admin-users
POST /api/admin/v1/admin-users
PUT /api/admin/v1/admin-users/{adminUserId}
GET /api/admin/v1/admin-roles
POST /api/admin/v1/admin-roles
PUT /api/admin/v1/admin-roles/{roleId}
PUT /api/admin/v1/admin-users/{adminUserId}/roles
GET /api/admin/v1/system-config
PUT /api/admin/v1/system-config
GET /api/admin/v1/notifications
POST /api/admin/v1/notifications/announcement
GET /api/admin/v1/audit-logs
```

后台权限要求：

1. Admin API 必须经过后台管理员鉴权。
2. 权限采用 RBAC。
3. 菜单权限和按钮权限分开控制。
4. 高危操作需要二次确认。
5. 模板发布、封禁用户、删除内容、修改系统配置必须写审计日志。

---

## 12. 数据库设计

### 12.1 通用要求

1. 所有核心表保留 `created_at`、`updated_at`、`deleted_at`。
2. 状态字段使用字符串枚举，便于后期扩展。
3. 金额字段预留使用 `DECIMAL(12,2)`。
4. 权益字段使用 JSON 预留。
5. 列表高频查询必须建索引。
6. 图片和视频文件不进 MySQL，只存 URL、storage key、尺寸、大小、checksum。

### 12.2 users

```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(64) NULL,
  phone VARCHAR(32) NULL,
  email VARCHAR(128) NULL,
  nickname VARCHAR(64) NOT NULL,
  avatar_url VARCHAR(512) NULL,
  bio VARCHAR(280) NULL,
  status VARCHAR(32) NOT NULL,
  user_type VARCHAR(32) NOT NULL DEFAULT 'NORMAL',
  elite_status VARCHAR(32) NOT NULL DEFAULT 'NONE',
  creator_status VARCHAR(32) NOT NULL DEFAULT 'NONE',
  membership_level VARCHAR(32) NOT NULL DEFAULT 'FREE',
  membership_expire_at DATETIME(3) NULL,
  force_points BIGINT NOT NULL DEFAULT 0,
  force_level INT NOT NULL DEFAULT 1,
  following_count BIGINT NOT NULL DEFAULT 0,
  follower_count BIGINT NOT NULL DEFAULT 0,
  post_count BIGINT NOT NULL DEFAULT 0,
  learning_article_count BIGINT NOT NULL DEFAULT 0,
  custom_template_count BIGINT NOT NULL DEFAULT 0,
  last_active_at DATETIME(3) NULL,
  settings_json JSON NULL,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_users_username (username),
  KEY idx_users_status (status),
  KEY idx_users_force (force_level, force_points),
  KEY idx_users_membership (membership_level, membership_expire_at)
);
```

### 12.3 verification_codes

```sql
CREATE TABLE verification_codes (
  id BIGINT PRIMARY KEY,
  scene VARCHAR(32) NOT NULL,
  phone VARCHAR(32) NOT NULL,
  code_hash VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  send_channel VARCHAR(32) NOT NULL DEFAULT 'SMS',
  send_ip VARCHAR(64) NULL,
  user_agent VARCHAR(512) NULL,
  expires_at DATETIME(3) NOT NULL,
  used_at DATETIME(3) NULL,
  attempt_count INT NOT NULL DEFAULT 0,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_verification_phone_scene (phone, scene, created_at),
  KEY idx_verification_expires (expires_at)
);
```

### 12.4 frame_templates

```sql
CREATE TABLE frame_templates (
  id BIGINT PRIMARY KEY,
  code VARCHAR(128) NOT NULL,
  name VARCHAR(128) NOT NULL,
  description VARCHAR(512) NULL,
  category_id BIGINT NULL,
  category_code VARCHAR(64) NOT NULL,
  tags_json JSON NULL,
  cover_url VARCHAR(512) NULL,
  preview_url VARCHAR(512) NULL,
  status VARCHAR(32) NOT NULL,
  latest_version_id BIGINT NULL,
  hot_mode VARCHAR(32) NOT NULL DEFAULT 'AUTO',
  manual_hot TINYINT(1) NOT NULL DEFAULT 0,
  hot_score DECIMAL(18,4) NOT NULL DEFAULT 0,
  sort_order INT NOT NULL DEFAULT 0,
  usage_count BIGINT NOT NULL DEFAULT 0,
  export_success_count BIGINT NOT NULL DEFAULT 0,
  favorite_count BIGINT NOT NULL DEFAULT 0,
  view_count BIGINT NOT NULL DEFAULT 0,
  is_member_only TINYINT(1) NOT NULL DEFAULT 0,
  is_paid TINYINT(1) NOT NULL DEFAULT 0,
  price_amount DECIMAL(12,2) NULL,
  price_currency VARCHAR(16) NULL,
  creator_user_id BIGINT NULL,
  revenue_share_json JSON NULL,
  extension_json JSON NULL,
  created_by BIGINT NULL,
  updated_by BIGINT NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  version INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_frame_templates_code (code),
  KEY idx_frame_templates_category_status (category_code, status),
  KEY idx_frame_templates_hot (hot_score, manual_hot),
  KEY idx_frame_templates_member_paid (is_member_only, is_paid)
);
```

### 12.5 frame_template_versions

```sql
CREATE TABLE frame_template_versions (
  id BIGINT PRIMARY KEY,
  template_id BIGINT NOT NULL,
  version_no INT NOT NULL,
  schema_version INT NOT NULL,
  template_json JSON NOT NULL,
  controls_json JSON NULL,
  compatibility_json JSON NULL,
  changelog VARCHAR(512) NULL,
  status VARCHAR(32) NOT NULL,
  min_app_version VARCHAR(32) NULL,
  created_by BIGINT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_template_version (template_id, version_no),
  KEY idx_template_versions_status (status)
);
```

### 12.6 template_favorites

```sql
CREATE TABLE template_favorites (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  template_id BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_template_fav_user_template (user_id, template_id),
  KEY idx_template_fav_template (template_id)
);
```

### 12.7 magic_potions

```sql
CREATE TABLE magic_potions (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  template_id BIGINT NOT NULL,
  template_version_id BIGINT NOT NULL,
  name VARCHAR(128) NOT NULL,
  potion_json JSON NOT NULL,
  default_export_format VARCHAR(32) NOT NULL DEFAULT 'JPEG',
  jpeg_quality INT NOT NULL DEFAULT 95,
  png_options_json JSON NULL,
  sync_to_cloud TINYINT(1) NOT NULL DEFAULT 0,
  is_member_feature TINYINT(1) NOT NULL DEFAULT 0,
  extension_json JSON NULL,
  last_used_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  KEY idx_potions_user_updated (user_id, updated_at),
  KEY idx_potions_template (template_id)
);
```

### 12.8 export_events

用于后台统计留影导出行为。导出仍然在 Android 本地完成，App 只上报不含原图路径和敏感 EXIF 的统计事件。

```sql
CREATE TABLE export_events (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  template_id BIGINT NULL,
  template_version_id BIGINT NULL,
  potion_id BIGINT NULL,
  input_format VARCHAR(32) NOT NULL,
  input_file_size BIGINT NULL,
  input_width INT NULL,
  input_height INT NULL,
  output_format VARCHAR(32) NOT NULL,
  jpeg_quality INT NULL,
  output_file_size BIGINT NULL,
  output_width INT NULL,
  output_height INT NULL,
  batch_size INT NOT NULL DEFAULT 1,
  batch_index INT NOT NULL DEFAULT 1,
  success TINYINT(1) NOT NULL,
  error_code VARCHAR(64) NULL,
  duration_ms BIGINT NULL,
  safe_mode TINYINT(1) NOT NULL DEFAULT 0,
  app_version VARCHAR(32) NULL,
  device_model VARCHAR(128) NULL,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_export_events_user_created (user_id, created_at),
  KEY idx_export_events_template_created (template_id, created_at),
  KEY idx_export_events_format_created (input_format, output_format, created_at),
  KEY idx_export_events_error (success, error_code, created_at)
);
```

### 12.9 posts

```sql
CREATE TABLE posts (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  content VARCHAR(2000) NULL,
  post_type VARCHAR(32) NOT NULL,
  feed_visibility VARCHAR(32) NOT NULL DEFAULT 'PUBLIC',
  status VARCHAR(32) NOT NULL,
  location_name VARCHAR(128) NULL,
  template_id BIGINT NULL,
  allow_original_display TINYINT(1) NOT NULL DEFAULT 0,
  original_upload_member_only TINYINT(1) NOT NULL DEFAULT 1,
  like_count BIGINT NOT NULL DEFAULT 0,
  favorite_count BIGINT NOT NULL DEFAULT 0,
  comment_count BIGINT NOT NULL DEFAULT 0,
  view_count BIGINT NOT NULL DEFAULT 0,
  report_count BIGINT NOT NULL DEFAULT 0,
  hot_score DECIMAL(18,4) NOT NULL DEFAULT 0,
  published_at DATETIME(3) NULL,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  version INT NOT NULL DEFAULT 0,
  KEY idx_posts_status_published (status, published_at),
  KEY idx_posts_user_created (user_id, created_at),
  KEY idx_posts_hot (hot_score)
);
```

### 12.10 post_media

```sql
CREATE TABLE post_media (
  id BIGINT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  media_type VARCHAR(32) NOT NULL,
  sort_order INT NOT NULL,
  url VARCHAR(512) NOT NULL,
  thumbnail_url VARCHAR(512) NULL,
  original_url VARCHAR(512) NULL,
  storage_key VARCHAR(512) NOT NULL,
  original_storage_key VARCHAR(512) NULL,
  width INT NULL,
  height INT NULL,
  duration_seconds INT NULL,
  file_size BIGINT NOT NULL,
  original_file_size BIGINT NULL,
  content_type VARCHAR(128) NOT NULL,
  checksum VARCHAR(128) NULL,
  exif_json JSON NULL,
  moderation_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_post_media_post (post_id, sort_order),
  KEY idx_post_media_type (media_type)
);
```

### 12.10.1 post_comments

社区评论独立成表，便于后台审核、举报聚合、用户个人主页展示和后续楼中楼扩展。当前实现支持一级评论和 `parent_id` 预留。

```sql
CREATE TABLE post_comments (
  id BIGINT PRIMARY KEY,
  post_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  parent_id BIGINT NULL,
  content VARCHAR(1000) NOT NULL,
  status VARCHAR(32) NOT NULL,
  like_count BIGINT NOT NULL DEFAULT 0,
  report_count BIGINT NOT NULL DEFAULT 0,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  version INT NOT NULL DEFAULT 0,
  KEY idx_post_comments_post_created (post_id, created_at),
  KEY idx_post_comments_user_created (user_id, created_at),
  KEY idx_post_comments_status_created (status, created_at)
);
```

### 12.11 follows

```sql
CREATE TABLE follows (
  id BIGINT PRIMARY KEY,
  follower_id BIGINT NOT NULL,
  followee_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_follows_pair (follower_id, followee_id),
  KEY idx_follows_followee (followee_id)
);
```

### 12.12 force_upgrades

```sql
CREATE TABLE force_upgrades (
  id BIGINT PRIMARY KEY,
  from_user_id BIGINT NOT NULL,
  to_user_id BIGINT NOT NULL,
  week_key VARCHAR(16) NOT NULL,
  points INT NOT NULL DEFAULT 1,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_force_week_pair (from_user_id, to_user_id, week_key),
  KEY idx_force_to_user (to_user_id, created_at)
);
```

### 12.13 learning_categories

```sql
CREATE TABLE learning_categories (
  id BIGINT PRIMARY KEY,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  parent_id BIGINT NULL,
  icon_url VARCHAR(512) NULL,
  sort_order INT NOT NULL DEFAULT 0,
  status VARCHAR(32) NOT NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_learning_categories_code (code),
  KEY idx_learning_categories_parent (parent_id, sort_order)
);
```

### 12.14 learning_articles

```sql
CREATE TABLE learning_articles (
  id BIGINT PRIMARY KEY,
  author_user_id BIGINT NULL,
  author_type VARCHAR(32) NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(160) NOT NULL,
  summary VARCHAR(500) NULL,
  cover_url VARCHAR(512) NULL,
  content_format VARCHAR(32) NOT NULL,
  content TEXT NOT NULL,
  tags_json JSON NULL,
  difficulty VARCHAR(32) NULL,
  estimated_minutes INT NULL,
  status VARCHAR(32) NOT NULL,
  review_status VARCHAR(32) NOT NULL DEFAULT 'NONE',
  review_note VARCHAR(1000) NULL,
  reviewed_by BIGINT NULL,
  reviewed_at DATETIME(3) NULL,
  view_count BIGINT NOT NULL DEFAULT 0,
  like_count BIGINT NOT NULL DEFAULT 0,
  favorite_count BIGINT NOT NULL DEFAULT 0,
  comment_count BIGINT NOT NULL DEFAULT 0,
  hot_score DECIMAL(18,4) NOT NULL DEFAULT 0,
  is_recommended TINYINT(1) NOT NULL DEFAULT 0,
  is_member_only TINYINT(1) NOT NULL DEFAULT 0,
  is_paid TINYINT(1) NOT NULL DEFAULT 0,
  price_amount DECIMAL(12,2) NULL,
  price_currency VARCHAR(16) NULL,
  published_at DATETIME(3) NULL,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  version INT NOT NULL DEFAULT 0,
  KEY idx_learning_category_status (category_id, status, published_at),
  KEY idx_learning_hot (hot_score),
  KEY idx_learning_author (author_user_id, created_at),
  FULLTEXT KEY ft_learning_title_summary (title, summary)
);
```

### 12.15 interactions

```sql
CREATE TABLE interactions (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  target_type VARCHAR(32) NOT NULL,
  target_id BIGINT NOT NULL,
  action_type VARCHAR(32) NOT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_interactions_once (user_id, target_type, target_id, action_type),
  KEY idx_interactions_target (target_type, target_id, action_type)
);
```

适用：

1. 帖子点赞。
2. 帖子收藏。
3. 评论点赞。
4. 互学点赞。
5. 互学收藏。

### 12.16 reports

```sql
CREATE TABLE reports (
  id BIGINT PRIMARY KEY,
  reporter_id BIGINT NOT NULL,
  target_type VARCHAR(32) NOT NULL,
  target_id BIGINT NOT NULL,
  reason VARCHAR(128) NOT NULL,
  description VARCHAR(1000) NULL,
  status VARCHAR(32) NOT NULL,
  handled_by BIGINT NULL,
  handled_at DATETIME(3) NULL,
  handle_note VARCHAR(1000) NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_reports_status_created (status, created_at),
  KEY idx_reports_target (target_type, target_id)
);
```

### 12.17 membership_plans

```sql
CREATE TABLE membership_plans (
  id BIGINT PRIMARY KEY,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  price_amount DECIMAL(12,2) NULL,
  price_currency VARCHAR(16) NULL,
  duration_days INT NULL,
  benefits_json JSON NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_membership_plans_code (code)
);
```

### 12.18 user_memberships

```sql
CREATE TABLE user_memberships (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  plan_id BIGINT NULL,
  status VARCHAR(32) NOT NULL,
  source VARCHAR(32) NULL,
  started_at DATETIME(3) NULL,
  expires_at DATETIME(3) NULL,
  benefits_snapshot_json JSON NULL,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  KEY idx_user_memberships_user (user_id, status, expires_at)
);
```

### 12.19 admin_audit_logs

```sql
CREATE TABLE admin_audit_logs (
  id BIGINT PRIMARY KEY,
  admin_id BIGINT NOT NULL,
  action VARCHAR(128) NOT NULL,
  target_type VARCHAR(64) NULL,
  target_id BIGINT NULL,
  request_id VARCHAR(64) NOT NULL,
  ip VARCHAR(64) NULL,
  user_agent VARCHAR(512) NULL,
  before_json JSON NULL,
  after_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_audit_admin_created (admin_id, created_at),
  KEY idx_audit_target (target_type, target_id)
);
```

### 12.20 admin_users

```sql
CREATE TABLE admin_users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(255) NULL,
  display_name VARCHAR(64) NOT NULL,
  avatar_url VARCHAR(512) NULL,
  status VARCHAR(32) NOT NULL,
  last_login_at DATETIME(3) NULL,
  last_login_ip VARCHAR(64) NULL,
  mfa_enabled TINYINT(1) NOT NULL DEFAULT 0,
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  UNIQUE KEY uk_admin_users_username (username),
  KEY idx_admin_users_status (status)
);
```

### 12.21 admin_roles

```sql
CREATE TABLE admin_roles (
  id BIGINT PRIMARY KEY,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  description VARCHAR(256) NULL,
  permissions_json JSON NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_admin_roles_code (code)
);
```

### 12.22 admin_user_roles

```sql
CREATE TABLE admin_user_roles (
  id BIGINT PRIMARY KEY,
  admin_user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_admin_user_role (admin_user_id, role_id),
  KEY idx_admin_user_roles_role (role_id)
);
```

### 12.23 oss_files

用于统一记录上传到阿里云 OSS 的文件，覆盖模板资源、社区图片、社区视频、互学封面、用户头像、用户导入 Logo 等。

```sql
CREATE TABLE oss_files (
  id BIGINT PRIMARY KEY,
  owner_user_id BIGINT NULL,
  biz_type VARCHAR(64) NOT NULL,
  biz_id BIGINT NULL,
  bucket_name VARCHAR(128) NOT NULL,
  object_key VARCHAR(512) NOT NULL,
  public_url VARCHAR(512) NULL,
  content_type VARCHAR(128) NOT NULL,
  file_ext VARCHAR(32) NULL,
  file_size BIGINT NOT NULL,
  width INT NULL,
  height INT NULL,
  duration_seconds INT NULL,
  checksum VARCHAR(128) NULL,
  status VARCHAR(32) NOT NULL,
  scan_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  extension_json JSON NULL,
  created_at DATETIME(3) NOT NULL,
  updated_at DATETIME(3) NOT NULL,
  deleted_at DATETIME(3) NULL,
  UNIQUE KEY uk_oss_files_object (bucket_name, object_key),
  KEY idx_oss_files_biz (biz_type, biz_id),
  KEY idx_oss_files_owner (owner_user_id, created_at)
);
```

### 12.24 app_config

```sql
CREATE TABLE app_config (
  config_key VARCHAR(128) PRIMARY KEY,
  config_value JSON NOT NULL,
  value_type VARCHAR(32) NOT NULL DEFAULT 'JSON',
  description VARCHAR(512) NULL,
  visible_to_client TINYINT(1) NOT NULL DEFAULT 0,
  updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL
);
```

### 12.25 notifications

```sql
CREATE TABLE notifications (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  notification_type VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  content VARCHAR(1000) NULL,
  target_type VARCHAR(64) NULL,
  target_id BIGINT NULL,
  read_at DATETIME(3) NULL,
  created_at DATETIME(3) NOT NULL,
  KEY idx_notifications_user_read (user_id, read_at, created_at),
  KEY idx_notifications_type (notification_type, created_at)
);
```

---

## 13. 异常码

### 13.1 规则

格式：

```text
RJLP-{DOMAIN}-{NUMBER}
```

### 13.2 通用

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-0000 | 200 | 成功 |
| RJLP-SYS-1000 | 500 | 未知系统错误 |
| RJLP-SYS-1001 | 400 | 参数校验失败 |
| RJLP-SYS-1002 | 400 | 请求体格式错误 |
| RJLP-SYS-1003 | 401 | 未登录 |
| RJLP-SYS-1004 | 403 | 无权限 |
| RJLP-SYS-1005 | 429 | 请求过于频繁 |
| RJLP-SYS-1006 | 409 | 数据重复 |
| RJLP-SYS-1007 | 404 | 资源不存在 |
| RJLP-SYS-1008 | 409 | 状态冲突 |

### 13.3 认证与权限

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-AUTH-1101 | 400 | 手机号格式错误 |
| RJLP-AUTH-1102 | 429 | 验证码发送过于频繁 |
| RJLP-AUTH-1103 | 400 | 验证码错误 |
| RJLP-AUTH-1104 | 400 | 验证码已过期 |
| RJLP-AUTH-1105 | 401 | Token 无效 |
| RJLP-AUTH-1106 | 401 | Token 已过期 |
| RJLP-AUTH-1107 | 403 | 后台角色无权限 |
| RJLP-AUTH-1108 | 403 | 开发绕过登录在当前环境不可用 |

### 13.4 模板

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-TEMPLATE-3001 | 404 | 模板不存在 |
| RJLP-TEMPLATE-3002 | 409 | 模板编码重复 |
| RJLP-TEMPLATE-3003 | 400 | 模板 JSON 错误 |
| RJLP-TEMPLATE-3004 | 404 | 模板版本不存在或下架 |
| RJLP-TEMPLATE-3005 | 400 | 模板资源缺失 |
| RJLP-TEMPLATE-3006 | 400 | App 版本不兼容 |
| RJLP-TEMPLATE-3007 | 409 | 已发布模板不能直接删除 |
| RJLP-TEMPLATE-3008 | 400 | 模板预览失败 |
| RJLP-TEMPLATE-3009 | 409 | 热门配置冲突 |

### 13.5 图片导入与导出

| 错误码 | 含义 |
|---|---|
| RJLP-EXPORT-6001 | 图片解码失败 |
| RJLP-EXPORT-6002 | EXIF 读取失败 |
| RJLP-EXPORT-6003 | 模板渲染失败 |
| RJLP-EXPORT-6004 | 内存不足 |
| RJLP-EXPORT-6005 | 输出编码失败 |
| RJLP-EXPORT-6006 | 保存失败 |
| RJLP-EXPORT-6007 | 用户取消 |
| RJLP-EXPORT-6008 | 批量数量超过 10 张 |
| RJLP-EXPORT-6011 | 磁盘空间不足 |
| RJLP-EXPORT-6013 | PNG 输出失败 |

### 13.6 文件与 OSS

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-FILE-5001 | 400 | 文件为空 |
| RJLP-FILE-5002 | 413 | 文件过大 |
| RJLP-FILE-5003 | 400 | 文件类型不支持 |
| RJLP-FILE-5004 | 500 | 上传阿里云 OSS 失败 |
| RJLP-FILE-5005 | 500 | 删除 OSS 文件失败 |
| RJLP-FILE-5006 | 400 | 文件校验失败 |
| RJLP-FILE-5007 | 403 | OSS 临时凭证无效 |
| RJLP-FILE-5008 | 409 | 文件扫描未通过 |

### 13.7 社区

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-COMMUNITY-4001 | 404 | 帖子不存在 |
| RJLP-COMMUNITY-4002 | 400 | 帖子内容为空 |
| RJLP-COMMUNITY-4003 | 400 | 图片数量超限 |
| RJLP-COMMUNITY-4004 | 400 | 图片大小超限 |
| RJLP-COMMUNITY-4005 | 400 | 视频时长超限 |
| RJLP-COMMUNITY-4006 | 404 | 评论不存在 |
| RJLP-COMMUNITY-4007 | 403 | 内容审核未通过 |
| RJLP-COMMUNITY-4008 | 409 | 重复互动 |
| RJLP-COMMUNITY-4009 | 400 | 举报原因不合法 |

### 13.8 互学

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-LEARNING-7001 | 404 | 互学内容不存在 |
| RJLP-LEARNING-7002 | 400 | 互学分类不存在 |
| RJLP-LEARNING-7003 | 403 | 非精英用户不能投稿 |
| RJLP-LEARNING-7004 | 409 | 内容状态不允许提交审核 |
| RJLP-LEARNING-7005 | 409 | 内容已审核 |
| RJLP-LEARNING-7006 | 400 | 标题或正文不合法 |

### 13.9 原力升级

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-FORCE-8001 | 400 | 不能给自己原力升级 |
| RJLP-FORCE-8002 | 409 | 本周已给该用户原力升级 |
| RJLP-FORCE-8003 | 403 | 目标用户不可接收原力点 |

### 13.10 会员预留

| 错误码 | HTTP | 含义 |
|---|---:|---|
| RJLP-MEMBER-8501 | 403 | 需要会员 |
| RJLP-MEMBER-8502 | 403 | 会员已过期 |
| RJLP-MEMBER-8503 | 402 | 需要购买 |

---

## 14. 日志与可观测

### 14.1 后端日志字段

1. timestamp。
2. level。
3. service。
4. env。
5. traceId。
6. requestId。
7. userId。
8. adminId。
9. method。
10. path。
11. status。
12. errorCode。
13. durationMs。
14. clientIp。
15. devBypass。

### 14.2 Android 日志

开发阶段记录：

1. 导入格式。
2. 文件大小。
3. 图片尺寸。
4. EXIF 读取结果。
5. 模板 ID。
6. 输出格式。
7. JPEG 质量。
8. 输出尺寸。
9. 每阶段耗时。
10. 错误码。

生产阶段：

1. 不记录原始文件路径。
2. 不记录 GPS。
3. 不记录用户敏感信息。
4. 只上报聚合性能和错误。

### 14.3 关键指标

模板：

1. 浏览量。
2. 收藏量。
3. 使用量。
4. 导出成功量。
5. 热门分。

导出：

1. 格式输入分布。
2. 输出格式分布。
3. JPEG 质量选择分布。
4. 导出耗时。
5. 失败错误码。
6. OOM 次数。

社区：

1. 发帖量。
2. 图片上传量。
3. 视频上传量。
4. 评论量。
5. 举报量。

互学：

1. 浏览量。
2. 点赞量。
3. 收藏量。
4. 投稿量。
5. 审核通过率。

---

## 15. 并发与生产级设计

### 15.1 万人级假设

1. 注册用户 1 万。
2. DAU 1000-3000。
3. 峰值在线 300-800。
4. 峰值 QPS 100-300。
5. 社区图片日上传 1000-5000。
6. 视频日上传 100-500。
7. 模板读取高频。
8. 互学文章读取高频。

### 15.2 后端

1. 无状态部署，可水平扩容。
2. 列表全部分页。
3. 图片视频走对象存储。
4. 热门模板、热门互学走 Redis 缓存。
5. 计数类字段可最终一致。
6. 关注流可先拉取关注用户 ID 后分页，后期再做时间线表。
7. 举报和审核必须有审计。

### 15.3 数据库

1. 高频查询有复合索引。
2. 避免大事务。
3. 不在事务里上传文件。
4. 模板发布使用乐观锁。
5. 原力升级使用唯一索引保证一周一次。
6. 点赞收藏使用唯一索引防重复。
7. 热门分定时任务计算。

### 15.4 限流

建议默认：

1. 发帖：每用户每分钟 3 次。
2. 评论：每用户每分钟 10 次。
3. 点赞：每用户每分钟 60 次。
4. 原力升级：业务规则每用户每周对同一用户 1 次。
5. 图片上传：单张 50MB，次数限流。
6. 视频上传：2 分钟，大小阈值后台可配置。
7. 互学投稿：精英用户每天 10 篇以内。

### 15.5 阿里云 OSS 策略

Bucket 建议：

1. `rjlp-public-assets`：模板封面、互学封面、公开展示图。
2. `rjlp-community-media`：社区图片和视频。
3. `rjlp-private-assets`：用户原图、待审核资源、未来会员资源。

上传策略：

1. App 不直接持有永久 AccessKey。
2. 后端生成临时上传凭证或服务端签名。
3. 上传前后端生成上传任务，限制文件类型、大小和业务场景。
4. 上传完成后 App 回调后端确认文件，后端写入 `oss_files`。
5. 后端对文件大小、content-type、扩展名和 checksum 做二次校验。
6. 原图默认放私有 Bucket。
7. 公开资源使用 CDN 分发，URL 可带版本号防缓存污染。

目录规范：

```text
templates/{templateId}/{version}/{filename}
community/images/{yyyy}/{MM}/{dd}/{userId}/{fileId}.{ext}
community/videos/{yyyy}/{MM}/{dd}/{userId}/{fileId}.{ext}
learning/{articleId}/{fileId}.{ext}
users/{userId}/avatar/{fileId}.{ext}
user-logo/{userId}/{fileId}.{ext}
```

安全：

1. 私有文件使用短时签名 URL。
2. 用户不能直接覆盖他人文件。
3. 删除业务数据时优先软删除文件记录，异步清理 OSS。
4. 文件扫描状态未通过时不能公开展示。

### 15.6 安全与隐私

账号安全：

1. 验证码限流。
2. Token 刷新机制。
3. 后台管理员密码哈希存储。
4. 后台高危操作审计。
5. 生产环境强制 HTTPS。

隐私：

1. GPS 默认移除。
2. 上传社区展示图默认不上传原图。
3. 用户原图和用户导入 Logo 不公开。
4. 日志不记录原始文件路径、GPS、验证码、Token。
5. 用户可删除自己发布的帖子和个人资料。

内容安全：

1. 图片、视频、文本预留内容安全审核接口。
2. 社区和互学都有举报入口。
3. 后台可隐藏、删除、恢复内容。
4. 封禁和禁言必须保留操作记录。

### 15.7 备份、灾备与数据保留

数据库：

1. MySQL 每日全量备份。
2. Binlog 保留至少 7-14 天。
3. 生产变更前先备份。
4. 重要表删除只做软删除。

OSS：

1. 关键 Bucket 开启版本控制或生命周期保护。
2. 私有原图设置生命周期策略，具体保留时长待确认。
3. 删除 OSS 文件使用异步任务，失败可重试。

Redis：

1. Redis 只存缓存和限流数据，不作为唯一数据源。
2. Redis 故障时核心读接口可降级到 MySQL。

恢复演练：

1. 每月至少演练一次测试环境恢复。
2. 记录恢复耗时和缺失数据。

### 15.8 通知体系

首期站内通知：

1. 互学投稿审核通过。
2. 互学投稿被驳回。
3. 帖子收到评论。
4. 评论收到回复。
5. 用户获得原力点。
6. 用户被关注。
7. 内容被后台处理。

后期预留：

1. Push 推送。
2. 邮件。
3. 短信。
4. 活动通知。
5. 会员到期提醒。

---

## 16. UI 方向

### 16.1 整体风格

关键词：

1. 优雅。
2. 经典。
3. 摄影画廊感。
4. 低饱和。
5. 细腻动画。
6. 不浮夸。

### 16.2 色彩建议

1. 旧纸白：`#FAF8F2`
2. 暖灰：`#F4F1EA`
3. 墨黑：`#242321`
4. 石青：`#6E7F78`
5. 暗红点缀：`#8C4A3F`
6. 雾蓝灰：`#7E8A92`

避免：

1. 高饱和荧光色。
2. 大面积紫蓝渐变。
3. 过度卡片堆叠。
4. 文字挤压。

### 16.3 留影 UI

1. 模板效果图是视觉核心。
2. 模板搜索清晰。
3. 热门模板横向展示。
4. 全部模板按分类展示。
5. 我的收藏靠近底部但易访问。
6. 编辑页面工具面板不遮挡照片主体。
7. 滑块触感顺滑。
8. 导出弹窗有明确进度和状态。

### 16.4 社区 UI

1. 图片和视频内容优先。
2. 推荐/最新/关注/主题活动使用顶部 Tab。
3. 帖子卡片简洁。
4. 举报入口不打扰但可找到。
5. 用户头像可点击进入主页。

### 16.5 互学 UI

1. 分类清晰。
2. 榜单可折叠。
3. 文章封面和标题清楚。
4. 阅读页排版舒适。
5. 点赞、收藏、浏览量展示克制。

### 16.6 我的 UI

1. 原力等级可视化。
2. 内容入口清晰。
3. 不放草稿。
4. 设置项简洁。

---

## 17. 开发期身份策略

### 17.1 App

正常模式：

1. 没有 token 或用户身份，不进入主页。
2. 跳转登录页。
3. 正式登录采用验证码登录。
4. 验证码登录成功后获取正式 token。

开发模式：

1. 自动注入开发用户。
2. 仍然生成 token 或开发身份头。
3. UI 可显示“开发身份”小标。

请求头：

```http
X-Dev-Mode: true
X-Dev-User-Id: 1000001
```

### 17.2 后台

开发模式：

1. 可自动使用开发管理员。
2. 不需要每次输入账号密码。

生产模式：

1. 必须登录。
2. 后台管理员使用账号密码或企业认证登录。
3. App 用户使用验证码登录。
4. JWT。
5. RBAC。
6. 审计日志。

安全要求：

1. 生产环境发现 dev bypass 开启直接启动失败。
2. 所有 dev bypass 请求写日志。

---

## 18. 测试计划

### 18.1 Android

图片导入：

1. JPEG。
2. PNG。
3. 50MB 以上大图。
4. 损坏文件。
5. EXIF 缺失。

编辑器：

1. 滑块实时预览。
2. 模板切换。
3. 魔药保存和应用。
4. 批量同步。
5. 单张独立调整。

导出：

1. JPEG 质量 70/85/95/100。
2. PNG 输出。
3. 10 张批量。
4. 大图串行导出。
5. 取消导出。
6. 不允许退出提示。
7. 存储空间不足。
8. OOM 兜底。

社区：

1. 9 张图限制。
2. 单张 50MB 限制。
3. 视频 2 分钟限制。
4. 关注流。
5. 举报。

互学：

1. 分类。
2. 热门/高赞/收藏榜。
3. 点赞收藏。
4. 精英用户投稿。

### 18.2 后端

1. 异常码覆盖。
2. 权限覆盖。
3. 上传校验。
4. 原力升级并发。
5. 点赞收藏唯一性。
6. 模板发布乐观锁。
7. 热门分定时任务。
8. 互学审核。
9. 社区举报处理。
10. 会员字段兼容。

### 18.3 后台

1. 模板傻瓜式创建。
2. 模板三方向预览。
3. 热门策略配置。
4. 社区隐藏/恢复。
5. 互学审核。
6. 用户精英状态修改。
7. 原力数据查看。
8. 审计日志。

---

## 19. 里程碑

### 阶段 0：工程骨架

1. Android 工程。
2. React 后台。
3. Spring Boot 后端。
4. MySQL + Flyway。
5. Redis + 阿里云 OSS。
6. 统一响应和异常码。
7. 日志 traceId。
8. 开发期自动身份。

### 阶段 1：留影 MVP

1. 留影四栏导航落地。
2. 模板列表：热门、全部、我的收藏。
3. 模板搜索。
4. 点击模板进入空编辑页。
5. 导入 JPEG/PNG。
6. JPEG/PNG 格式校验和错误提示。
7. 滑块调节。
8. JPEG 质量滑块默认 95。
9. JPEG/PNG 输出选项。
10. 单图导出进度。

### 阶段 2：批量、大图、魔药

1. 一次最多 10 张。
2. 批量同步。
3. 单张独立调整。
4. 魔药保存和应用。
5. 大图安全模式。
6. 批量导出弹窗和进度。

### 阶段 3：后台模板编辑器

1. 完整设计器画布。
2. 拖拽式图层管理。
3. 资源面板和属性面板。
4. 参数控件配置。
5. 横图/竖图/方图实时预览。
6. 撤销/重做、吸附、参考线、对齐。
7. 发布。
8. 热门模板策略。
9. 会员/付费字段预留。

### 阶段 4：社区

1. 推荐流。
2. 最新流。
3. 关注流。
4. 主题活动流占位。
5. 图片/视频发帖。
6. 评论。
7. 点赞收藏。
8. 举报。
9. 用户主页。
10. 原力升级。

### 阶段 5：互学

1. 分类。
2. 文章列表。
3. 热门/高赞/收藏榜。
4. 阅读页。
5. 点赞收藏。
6. 精英用户投稿。
7. 后台审核。
8. 数据统计。

### 阶段 6：生产化

1. 压测。
2. 慢 SQL 优化。
3. 缓存。
4. 监控。
5. 审计。
6. 安全检查。
7. 生产禁用 dev bypass。

---

## 20. 验收标准

### 20.1 留影

1. 底部导航为留影、社区、互学、我的。
2. 留影内有热门模板、全部模板、我的收藏。
3. 模板可搜索。
4. 点击模板进入空编辑页。
5. 右上角可导入 JPEG、PNG。
6. 一次最多处理 10 张。
7. 滑块调节实时预览。
8. JPEG 质量滑块默认 95。
9. 可导出 JPEG、PNG。
10. 导出有弹窗和进度条。
11. 大图处理有进度和安全提示。
12. 魔药命名正确，全 App 统一使用“魔药”。

### 20.2 社区

1. 推荐、最新、关注、主题活动入口存在。
2. 支持图片和视频帖子。
3. 图片最多 9 张。
4. 图片单张当前不超过 50MB。
5. 视频不超过 2 分钟。
6. 帖子、评论、用户可举报。
7. 用户主页可关注。
8. 用户主页可原力升级。
9. 原力等级按规则计算。

### 20.3 互学

1. 第三个导航为互学。
2. 有分类。
3. 有热门区、高赞区、收藏区。
4. 有浏览量、点赞量、收藏量。
5. 后台管理员可发布编辑。
6. 精英用户可投稿。
7. 精英投稿需后台审核。

### 20.4 我的

1. 展示我发布的帖子。
2. 展示我收藏的帖子。
3. 展示我点赞过的帖子。
4. 展示我的魔药。
5. 展示我的互学内容。
6. 不展示草稿。
7. 显示原力等级和原力点。

### 20.5 后台

1. 模板编辑不需要改代码。
2. 热门模板策略可配置。
3. 社区内容可管理。
4. 互学内容和审核可管理。
5. 用户、精英用户、创作者预留字段可管理。
6. 会员/收费字段已预留。
7. 数据统计中心有总览、趋势图、排行榜、漏斗图、错误码统计和 CSV 导出。
8. 图表和操作图标使用 Ant Design Icons + ECharts，视觉精美、信息清晰。
9. 操作有审计日志。

---

## 21. 已确定事项

1. 图片格式：
   - 输入仅支持 JPEG、PNG。
   - 输出仅支持 JPEG、PNG。
   - 不支持其他相机原始格式。

2. App 登录方式：
   - 开发期自动用户。
   - 架构按正式登录设计。
   - 正式登录采用验证码登录。

3. 后台组件库：
   - 使用 Ant Design。
   - 图标使用 Ant Design Icons。
   - 数据图表使用 ECharts。

4. ORM：
   - 使用 MyBatis-Plus。

5. 云存储：
   - 使用阿里云 OSS。

6. 社区原图上传：
   - 本期字段保留，入口默认隐藏。
   - 后续可配置为仅会员可发送原图。

7. 互学内容编辑器：
   - 使用 Markdown + 富文本预览。
   - 后台管理员和精英用户都使用可视化编辑界面。

8. 模板编辑器：
   - 第一阶段即建设完整设计器。
   - 保留 JSON 高级模式，但普通运营不需要接触代码或 JSON。

---

## 22. 风险与注意事项

1. **JPEG 不是绝对无损**
   - 文案要表达高质量和视觉低损，不能承诺 JPEG 无损。

2. **大图内存风险**
   - 必须代理预览、导出串行、及时释放 Bitmap。

3. **模板完整设计器范围容易失控**
   - 第一阶段按完整设计器建设，但边界限定在照片边框模板设计，不做通用 Photoshop/修图软件能力。

4. **社区视频成本**
   - 视频占存储和带宽，需限制时长、大小和后期转码策略。

5. **用户原力升级防刷**
   - 一周一次必须由数据库唯一索引兜底。

6. **会员字段不能太晚加**
   - 本文已在用户、模板、帖子、互学、魔药等表中预留字段。

7. **开发免登录不能进入生产**
   - 生产启动检查必须硬性阻止。

---

## 23. 推荐下一步

1. 先确认第 24 节仍需拍板事项。
2. 基于第 21 节已确定事项搭建三端工程骨架。
3. 先完成留影模板列表和单图 JPEG/PNG 导出闭环。
4. 再做批量 10 张、大图安全模式和魔药。
5. 尽早启动后台完整模板设计器，因为它会影响模板 JSON 和 App 渲染协议。
6. 最后推进社区、互学、原力升级、会员预留和数据统计中心完善。

---

## 24. 仍需确认事项

以下事项不阻塞工程骨架，但会影响成本、上线合规和后续体验，需要在进入对应阶段前确认。

### 24.1 登录与短信

1. 短信服务商：阿里云短信、腾讯云短信、第三方聚合服务。
2. 验证码短信签名和模板文案。
3. 是否允许同一手机号多设备同时登录。
4. token 有效期和刷新 token 有效期。
5. 后台管理员是否只用账号密码，还是接企业微信/飞书/钉钉 SSO。

### 24.2 画质与大图

1. JPEG 默认质量是否固定 95，还是允许后台下发默认值。
2. PNG 输出是否默认开放，还是作为高级设置放在导出面板里。
3. 大图安全模式触发阈值，例如文件大小、像素数、可用内存比例。
4. 是否需要在导出前展示预计文件大小。
5. 是否需要保留全部 EXIF，还是只保留基础拍摄参数。

### 24.3 社区与内容安全

1. 内容安全服务商：阿里云内容安全、腾讯云、人工审核优先。
2. 社区视频大小上限，目前只确定时长不超过 2 分钟。
3. 视频是否需要服务端转码和多清晰度。
4. 社区是否开放私密发布或仅自己可见。
5. 举报处理 SLA，例如 24 小时内处理。

### 24.4 会员与收费

1. 会员权益包：原图上传、高级模板、高质量导出、云同步、批量上限等如何组合。
2. 是否做单模板购买。
3. 是否做创作者分成。
4. 支付渠道：微信支付、支付宝、应用商店内购。
5. 退款和权益回收规则。

### 24.5 存储与数据保留

1. 社区展示图保留时长。
2. 私有原图保留时长。
3. 用户注销后资源删除策略。
4. OSS CDN 域名和防盗链策略。
5. 备份保留周期和恢复目标：RPO/RTO。

### 24.6 推送与通知

1. 是否接入厂商 Push。
2. 通知是否支持评论、关注、原力升级实时提醒。
3. 用户是否可关闭某类通知。
4. 是否需要消息免打扰时间段。

### 24.7 法务与合规

1. 隐私政策。
2. 用户协议。
3. 社区规范。
4. 会员服务协议。
5. 用户上传内容版权声明。
6. 未成年人保护相关提示。
7. 品牌 Logo 和字体授权边界。

### 24.8 设计与品牌

1. App 图标和品牌视觉主方向。
2. 首批模板的具体视觉风格和数量。
3. 后台统计大屏是否需要深色主题。
4. 是否需要运营活动专题页。
