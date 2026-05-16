import { Button, Card, Form, Input, Modal, Select, Space, Table, Tabs, Tag, Typography, message } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { apiGet, apiPost, apiPut, type PageResult } from '../api/client';
import type { AdminAccount, AdminAuditLog, AdminRole } from '../api/types';
import PageHeader from '../components/PageHeader';

type PermissionPayload = {
  allPermissions: string[];
  currentPermissions: string[];
};

type RoleForm = {
  code: string;
  name: string;
  description?: string;
  permissions: string[];
  status: string;
};

function parsePermissions(role: AdminRole) {
  try {
    const value = JSON.parse(role.permissionsJson) as unknown;
    return Array.isArray(value) ? value.filter((item): item is string => typeof item === 'string') : [];
  } catch {
    return [];
  }
}

export default function SecurityPage() {
  const [permissions, setPermissions] = useState<PermissionPayload>({ allPermissions: [], currentPermissions: [] });
  const [roles, setRoles] = useState<AdminRole[]>([]);
  const [admins, setAdmins] = useState<AdminAccount[]>([]);
  const [auditLogs, setAuditLogs] = useState<AdminAuditLog[]>([]);
  const [auditAdminId, setAuditAdminId] = useState<string>('');
  const [auditAction, setAuditAction] = useState<string>('');
  const [auditDetail, setAuditDetail] = useState<AdminAuditLog | null>(null);
  const [editingRole, setEditingRole] = useState<AdminRole | null>(null);
  const [roleModalOpen, setRoleModalOpen] = useState(false);
  const [assigningAdmin, setAssigningAdmin] = useState<AdminAccount | null>(null);
  const [assignedRoleIds, setAssignedRoleIds] = useState<number[]>([]);
  const [loading, setLoading] = useState(false);
  const [roleForm] = Form.useForm<RoleForm>();

  async function load() {
    setLoading(true);
    try {
      const auditParams: Record<string, string | number> = { page: 1, size: 40 };
      if (auditAdminId) auditParams.adminId = Number(auditAdminId);
      if (auditAction) auditParams.action = auditAction;
      const [nextPermissions, nextRoles, nextAdmins, nextAuditLogs] = await Promise.all([
        apiGet<PermissionPayload>('/admin/v1/security/permissions'),
        apiGet<AdminRole[]>('/admin/v1/security/roles'),
        apiGet<PageResult<AdminAccount>>('/admin/v1/security/admins', { page: 1, size: 30 }),
        apiGet<PageResult<AdminAuditLog>>('/admin/v1/security/audit-logs', auditParams),
      ]);
      setPermissions(nextPermissions);
      setRoles(nextRoles);
      setAdmins(nextAdmins.records ?? []);
      setAuditLogs(nextAuditLogs.records ?? []);
    } finally {
      setLoading(false);
    }
  }

  function openRoleModal(role?: AdminRole) {
    setEditingRole(role ?? null);
    roleForm.setFieldsValue({
      code: role?.code ?? '',
      name: role?.name ?? '',
      description: role?.description ?? '',
      permissions: role ? parsePermissions(role) : [],
      status: role?.status ?? 'ACTIVE',
    });
    setRoleModalOpen(true);
  }

  async function saveRole() {
    const values = await roleForm.validateFields();
    if (editingRole) {
      await apiPut<AdminRole>(`/admin/v1/security/roles/${editingRole.id}`, values);
      message.success('角色已更新');
    } else {
      await apiPost<AdminRole>('/admin/v1/security/roles', values);
      message.success('角色已创建');
    }
    setRoleModalOpen(false);
    await load();
  }

  async function openAssignModal(admin: AdminAccount) {
    setAssigningAdmin(admin);
    const adminRoles = await apiGet<AdminRole[]>(`/admin/v1/security/admins/${admin.id}/roles`);
    setAssignedRoleIds(adminRoles.map((role) => role.id));
  }

  async function saveAssignedRoles() {
    if (!assigningAdmin) return;
    await apiPut<AdminRole[]>(`/admin/v1/security/admins/${assigningAdmin.id}/roles`, { roleIds: assignedRoleIds });
    message.success('管理员角色已更新');
    setAssigningAdmin(null);
    await load();
  }

  useEffect(() => {
    load();
  }, []);

  const roleOptions = useMemo(
    () => roles.map((role) => ({ label: `${role.name} (${role.code})`, value: role.id })),
    [roles],
  );

  const permissionOptions = useMemo(
    () => permissions.allPermissions.map((permission) => ({ label: permission, value: permission })),
    [permissions.allPermissions],
  );

  return (
    <>
      <PageHeader title="权限与审计" description="集中管理后台角色、管理员授权和关键操作审计，生产环境建议按岗位最小权限分配。" />

      <Card>
        <Space wrap>
          <Typography.Text strong>当前权限</Typography.Text>
          {permissions.currentPermissions.map((permission) => (
            <Tag color={permission === '*' ? 'gold' : 'blue'} key={permission}>
              {permission}
            </Tag>
          ))}
        </Space>
      </Card>

      <Tabs
        className="section-card"
        items={[
          {
            key: 'roles',
            label: '角色权限',
            children: (
              <Card
                title="角色列表"
                extra={<Button type="primary" onClick={() => openRoleModal()}>新建角色</Button>}
              >
                <Table<AdminRole>
                  loading={loading}
                  rowKey="id"
                  dataSource={roles}
                  columns={[
                    { title: '角色编码', dataIndex: 'code', width: 160 },
                    { title: '角色名称', dataIndex: 'name', width: 160 },
                    { title: '状态', dataIndex: 'status', width: 100, render: (value: string) => <Tag color={value === 'ACTIVE' ? 'green' : 'default'}>{value}</Tag> },
                    {
                      title: '权限',
                      dataIndex: 'permissionsJson',
                      render: (_, role) => (
                        <Space size={[0, 6]} wrap>
                          {parsePermissions(role).slice(0, 8).map((permission) => <Tag key={permission}>{permission}</Tag>)}
                          {parsePermissions(role).length > 8 ? <Tag>+{parsePermissions(role).length - 8}</Tag> : null}
                        </Space>
                      ),
                    },
                    { title: '说明', dataIndex: 'description' },
                    {
                      title: '操作',
                      width: 100,
                      render: (_, role) => <Button size="small" onClick={() => openRoleModal(role)}>编辑</Button>,
                    },
                  ]}
                />
              </Card>
            ),
          },
          {
            key: 'admins',
            label: '管理员授权',
            children: (
              <Card title="管理员列表">
                <Table<AdminAccount>
                  loading={loading}
                  rowKey="id"
                  dataSource={admins}
                  columns={[
                    { title: 'ID', dataIndex: 'id', width: 120 },
                    { title: '账号', dataIndex: 'username', width: 160 },
                    { title: '名称', dataIndex: 'displayName', width: 160 },
                    { title: '状态', dataIndex: 'status', width: 100, render: (value: string) => <Tag color={value === 'ACTIVE' ? 'green' : 'default'}>{value}</Tag> },
                    { title: '最近登录', dataIndex: 'lastLoginAt', width: 190 },
                    { title: '登录 IP', dataIndex: 'lastLoginIp', width: 150 },
                    {
                      title: '操作',
                      width: 120,
                      render: (_, admin) => <Button size="small" onClick={() => openAssignModal(admin)}>分配角色</Button>,
                    },
                  ]}
                />
              </Card>
            ),
          },
          {
            key: 'audit',
            label: '审计日志',
            children: (
              <Card
                title="最近操作"
                extra={
                  <Space>
                    <Input
                      allowClear
                      placeholder="管理员 ID"
                      style={{ width: 130 }}
                      value={auditAdminId}
                      onChange={(event) => setAuditAdminId(event.target.value)}
                    />
                    <Input
                      allowClear
                      placeholder="动作关键词"
                      style={{ width: 180 }}
                      value={auditAction}
                      onChange={(event) => setAuditAction(event.target.value)}
                    />
                    <Button onClick={load}>筛选</Button>
                  </Space>
                }
              >
                <Table<AdminAuditLog>
                  loading={loading}
                  rowKey="id"
                  dataSource={auditLogs}
                  columns={[
                    { title: '时间', dataIndex: 'createdAt', width: 190 },
                    { title: '管理员', dataIndex: 'adminId', width: 110 },
                    { title: '动作', dataIndex: 'action', width: 260 },
                    { title: '对象', render: (_, log) => `${log.targetType ?? '-'}${log.targetId ? ` #${log.targetId}` : ''}`, width: 180 },
                    { title: 'IP', dataIndex: 'ip', width: 150 },
                    { title: '请求 ID', dataIndex: 'requestId', ellipsis: true },
                    { title: '详情', width: 90, render: (_, log) => <Button size="small" onClick={() => setAuditDetail(log)}>查看</Button> },
                  ]}
                />
              </Card>
            ),
          },
        ]}
      />

      <Modal
        open={roleModalOpen}
        title={editingRole ? '编辑角色' : '新建角色'}
        okText="保存"
        cancelText="取消"
        onOk={saveRole}
        onCancel={() => setRoleModalOpen(false)}
        width={720}
      >
        <Form<RoleForm> form={roleForm} layout="vertical">
          <Form.Item label="角色编码" name="code" rules={[{ required: true }]}>
            <Input placeholder="content_operator" />
          </Form.Item>
          <Form.Item label="角色名称" name="name" rules={[{ required: true }]}>
            <Input placeholder="内容运营" />
          </Form.Item>
          <Form.Item label="说明" name="description">
            <Input.TextArea rows={3} />
          </Form.Item>
          <Form.Item label="权限" name="permissions" rules={[{ required: true }]}>
            <Select mode="multiple" options={permissionOptions} />
          </Form.Item>
          <Form.Item label="状态" name="status" rules={[{ required: true }]}>
            <Select options={[{ label: '启用', value: 'ACTIVE' }, { label: '停用', value: 'DISABLED' }]} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        open={Boolean(assigningAdmin)}
        title={`分配角色：${assigningAdmin?.displayName ?? ''}`}
        okText="保存"
        cancelText="取消"
        onOk={saveAssignedRoles}
        onCancel={() => setAssigningAdmin(null)}
      >
        <Select
          mode="multiple"
          style={{ width: '100%' }}
          value={assignedRoleIds}
          options={roleOptions}
          onChange={setAssignedRoleIds}
        />
      </Modal>

      <Modal
        open={Boolean(auditDetail)}
        title="审计详情"
        footer={null}
        onCancel={() => setAuditDetail(null)}
        width={760}
      >
        <Space direction="vertical" style={{ width: '100%' }}>
          <Typography.Text>动作：{auditDetail?.action}</Typography.Text>
          <Typography.Text>对象：{auditDetail?.targetType ?? '-'} {auditDetail?.targetId ?? ''}</Typography.Text>
          <Typography.Text>IP：{auditDetail?.ip ?? '-'}</Typography.Text>
          <Typography.Text>User-Agent：{auditDetail?.userAgent ?? '-'}</Typography.Text>
          <Typography.Text>请求 ID：{auditDetail?.requestId ?? '-'}</Typography.Text>
          <Input.TextArea readOnly rows={5} value={auditDetail?.beforeJson ?? '无变更前数据'} />
          <Input.TextArea readOnly rows={5} value={auditDetail?.afterJson ?? '无变更后数据'} />
        </Space>
      </Modal>
    </>
  );
}
