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

CREATE TABLE template_favorites (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  template_id BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_template_fav_user_template (user_id, template_id),
  KEY idx_template_fav_template (template_id)
);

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

CREATE TABLE admin_user_roles (
  id BIGINT PRIMARY KEY,
  admin_user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME(3) NOT NULL,
  UNIQUE KEY uk_admin_user_role (admin_user_id, role_id),
  KEY idx_admin_user_roles_role (role_id)
);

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

CREATE TABLE app_config (
  config_key VARCHAR(128) PRIMARY KEY,
  config_value JSON NOT NULL,
  value_type VARCHAR(32) NOT NULL DEFAULT 'JSON',
  description VARCHAR(512) NULL,
  visible_to_client TINYINT(1) NOT NULL DEFAULT 0,
  updated_by BIGINT NULL,
  updated_at DATETIME(3) NOT NULL
);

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
