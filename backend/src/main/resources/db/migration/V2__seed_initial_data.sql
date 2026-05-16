INSERT INTO users (
  id, username, phone, nickname, status, user_type, elite_status, creator_status,
  membership_level, force_points, force_level, following_count, follower_count,
  post_count, learning_article_count, custom_template_count, settings_json,
  extension_json, created_at, updated_at, version
) VALUES (
  1000001, 'dev-user', '13800000000', '开发用户', 'ACTIVE', 'NORMAL', 'NONE', 'NONE',
  'FREE', 0, 1, 0, 0, 0, 0, 0, '{}',
  '{}', NOW(3), NOW(3), 0
) ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);

INSERT INTO frame_templates (
  id, code, name, description, category_code, tags_json, cover_url, preview_url,
  status, hot_mode, manual_hot, hot_score, sort_order, usage_count, export_success_count,
  favorite_count, view_count, is_member_only, is_paid, created_at, updated_at, version
) VALUES
  (2000001, 'minimal-paper-white', '素纸留白', '暖白纸张质感，底部展示标题和 EXIF 摘要。', 'minimal', '["极简","留白","参数"]', '', '',
   'PUBLISHED', 'AUTO', 1, 100, 1, 0, 0, 0, 0, 0, 0, NOW(3), NOW(3), 0),
  (2000002, 'gallery-black-border', '黑边画廊', '低饱和黑色画廊边框，适合高对比照片。', 'gallery', '["黑边","画廊","经典"]', '', '',
   'PUBLISHED', 'AUTO', 0, 80, 2, 0, 0, 0, 0, 0, 0, NOW(3), NOW(3), 0),
  (2000003, 'polaroid-daily-note', '拍立得日签', '大底边拍立得风格，可写今日留影标题。', 'polaroid', '["拍立得","日签","复古"]', '', '',
   'PUBLISHED', 'AUTO', 0, 70, 3, 0, 0, 0, 0, 0, 0, NOW(3), NOW(3), 0)
ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);

INSERT INTO frame_template_versions (
  id, template_id, version_no, schema_version, template_json, controls_json,
  compatibility_json, changelog, status, min_app_version, created_at
) VALUES
  (2100001, 2000001, 1, 1, '{"schemaVersion":1,"formats":["JPEG","PNG"],"defaultFormat":"JPEG","jpegQuality":{"default":95,"min":70,"max":100},"canvas":{"background":{"type":"solid","color":"#F4F1EA"}}}', '{}', '{}', '初始版本', 'PUBLISHED', '0.1.0', NOW(3)),
  (2100002, 2000002, 1, 1, '{"schemaVersion":1,"formats":["JPEG","PNG"],"defaultFormat":"JPEG","jpegQuality":{"default":95,"min":70,"max":100},"canvas":{"background":{"type":"solid","color":"#242321"}}}', '{}', '{}', '初始版本', 'PUBLISHED', '0.1.0', NOW(3)),
  (2100003, 2000003, 1, 1, '{"schemaVersion":1,"formats":["JPEG","PNG"],"defaultFormat":"JPEG","jpegQuality":{"default":95,"min":70,"max":100},"canvas":{"background":{"type":"solid","color":"#FAF8F2"}}}', '{}', '{}', '初始版本', 'PUBLISHED', '0.1.0', NOW(3))
ON DUPLICATE KEY UPDATE changelog = VALUES(changelog);

UPDATE frame_templates SET latest_version_id = 2100001 WHERE id = 2000001;
UPDATE frame_templates SET latest_version_id = 2100002 WHERE id = 2000002;
UPDATE frame_templates SET latest_version_id = 2100003 WHERE id = 2000003;

INSERT INTO learning_categories (
  id, code, name, sort_order, status, created_at, updated_at
) VALUES
  (3000001, 'beginner', '新手入门', 1, 'ENABLED', NOW(3), NOW(3)),
  (3000002, 'composition', '构图', 2, 'ENABLED', NOW(3), NOW(3)),
  (3000003, 'light', '光影', 3, 'ENABLED', NOW(3), NOW(3)),
  (3000004, 'color', '色彩', 4, 'ENABLED', NOW(3), NOW(3))
ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);

INSERT INTO learning_articles (
  id, author_type, category_id, title, summary, content_format, content,
  tags_json, difficulty, estimated_minutes, status, review_status, view_count,
  like_count, favorite_count, comment_count, hot_score, is_recommended,
  is_member_only, is_paid, published_at, extension_json, created_at, updated_at, version
) VALUES (
  3100001, 'ADMIN', 3000001, '如何让照片边框更耐看',
  '从留白、字体、颜色和 EXIF 信息密度四个角度建立边框审美。',
  'MARKDOWN',
  '# 如何让照片边框更耐看\n\n边框不是装饰越多越好，照片主体、留白和信息层级需要一起考虑。',
  '["边框","审美","入门"]', 'BEGINNER', 5, 'PUBLISHED', 'APPROVED',
  0, 0, 0, 0, 10, 1, 0, 0, NOW(3), '{}', NOW(3), NOW(3), 0
) ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);

INSERT INTO app_config (
  config_key, config_value, value_type, description, visible_to_client, updated_at
) VALUES
  ('batch.limit', '10', 'NUMBER', '单次留影批量处理上限', 1, NOW(3)),
  ('export.jpeg.defaultQuality', '95', 'NUMBER', '默认 JPEG 输出质量', 1, NOW(3)),
  ('export.png.enabled', 'true', 'BOOLEAN', '是否开放 PNG 输出', 1, NOW(3)),
  ('community.image.maxCount', '9', 'NUMBER', '社区单帖图片数量上限', 1, NOW(3)),
  ('community.image.maxSizeMb', '50', 'NUMBER', '社区单图大小上限 MB', 1, NOW(3)),
  ('community.video.maxDurationSeconds', '120', 'NUMBER', '社区视频时长上限秒', 1, NOW(3))
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), updated_at = VALUES(updated_at);
