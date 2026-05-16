# 2026-05-16 社区链路开发补充

## 本轮完成

- 后端关注流已从占位读取改为按 `follows` 表中 `ACTIVE` 关注关系过滤。
- 新增数据库迁移 `V6__community_following_indexes.sql`，补充关注流和公开帖子查询索引。
- 关注/取关会用 SQL 原子更新 `following_count` 和 `follower_count`，避免并发下计数被覆盖。
- 限流规则新增 `user_relation`，覆盖关注、取关、原力升级，并可在后台“限流观察”页查看。
- Android 网络层新增关注流、主题流、帖子详情、评论列表、发表评论、举报帖子、关注作者接口封装。
- Android 社区页新增帖子详情/评论弹窗、举报弹窗、关注作者入口，并接入关注流筛选。

## 验证结果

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

## 后续建议

- 社区图片展示目前仍以轻量占位为主，下一步建议接入 Coil 展示帖子媒体缩略图。
- 社区详情弹窗已经具备评论和关注入口，后续可升级为独立帖子详情页，承载更多媒体、用户主页跳转和评论分页。
- 主题活动流后端接口已预留，后续需要新增活动实体、活动报名/投稿关系和后台活动运营页。
