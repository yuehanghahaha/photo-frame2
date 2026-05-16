INSERT INTO admin_users (
  id, username, password_hash, display_name, avatar_url, status,
  last_login_at, last_login_ip, mfa_enabled, extension_json,
  created_at, updated_at, deleted_at
) VALUES (
  1, 'admin', NULL, 'Local Admin', NULL, 'ACTIVE',
  NULL, NULL, 0, '{}',
  NOW(3), NOW(3), NULL
)
ON DUPLICATE KEY UPDATE
  display_name = VALUES(display_name),
  status = VALUES(status),
  updated_at = VALUES(updated_at);
