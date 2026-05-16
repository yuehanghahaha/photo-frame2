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

INSERT INTO posts (
  id, user_id, content, post_type, feed_visibility, status, location_name, template_id,
  allow_original_display, original_upload_member_only, like_count, favorite_count,
  comment_count, view_count, report_count, hot_score, published_at, extension_json,
  created_at, updated_at, version
) VALUES (
  4000001, 1000001, '今天试了一张低饱和街角照片，素纸留白模板很适合做日常记录。',
  'IMAGE', 'PUBLIC', 'PUBLISHED', '城市街角', 2000001, 0, 1,
  12, 4, 1, 188, 0, 56.0000, NOW(3), '{}', NOW(3), NOW(3), 0
) ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);

INSERT INTO post_media (
  id, post_id, media_type, sort_order, url, thumbnail_url, storage_key, width, height,
  file_size, content_type, moderation_status, extension_json, created_at
) VALUES (
  4100001, 4000001, 'IMAGE', 1,
  'https://example.com/dev/community/street-frame.jpg',
  'https://example.com/dev/community/street-frame-thumb.jpg',
  'community/dev/street-frame.jpg', 1600, 1067, 2048000, 'image/jpeg',
  'APPROVED', '{}', NOW(3)
) ON DUPLICATE KEY UPDATE created_at = VALUES(created_at);

INSERT INTO post_comments (
  id, post_id, user_id, content, status, like_count, report_count, extension_json,
  created_at, updated_at, version
) VALUES (
  4200001, 4000001, 1000001, '留白和字体比例很舒服，可以作为模板审核示例。', 'VISIBLE',
  2, 0, '{}', NOW(3), NOW(3), 0
) ON DUPLICATE KEY UPDATE updated_at = VALUES(updated_at);
