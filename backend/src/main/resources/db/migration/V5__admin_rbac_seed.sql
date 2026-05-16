INSERT INTO admin_roles (
  id, code, name, description, permissions_json, status, created_at, updated_at
) VALUES
  (
    9000001,
    'super_admin',
    '超级管理员',
    '拥有后台全部权限。生产环境请只分配给可信负责人。',
    '["*"]',
    'ACTIVE',
    NOW(3),
    NOW(3)
  ),
  (
    9000002,
    'content_operator',
    '内容运营',
    '管理模板、社区、互学内容和用户反馈。',
    '["dashboard:read","statistics:read","templates:read","templates:write","community:read","community:moderate","learning:read","learning:write","learning:review","users:read","files:read"]',
    'ACTIVE',
    NOW(3),
    NOW(3)
  ),
  (
    9000003,
    'viewer',
    '只读观察员',
    '可查看运营数据、模板、社区、互学、用户和文件台账，不可修改。',
    '["dashboard:read","statistics:read","templates:read","community:read","learning:read","users:read","files:read","settings:read","security:read"]',
    'ACTIVE',
    NOW(3),
    NOW(3)
  )
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  permissions_json = VALUES(permissions_json),
  status = VALUES(status),
  updated_at = VALUES(updated_at);

INSERT INTO admin_user_roles (
  id, admin_user_id, role_id, created_at
) VALUES (
  9100001, 1, 9000001, NOW(3)
) ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);
