import { Button, Card, Space, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, apiPut, type PageResult } from '../api/client';
import type { User } from '../api/types';
import PageHeader from '../components/PageHeader';

export default function UserPage() {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(false);

  async function loadUsers() {
    setLoading(true);
    try {
      const page = await apiGet<PageResult<User>>('/admin/v1/users', { page: 1, size: 50 });
      setUsers(page.records ?? []);
    } finally {
      setLoading(false);
    }
  }

  async function updateStatus(id: number, status: string) {
    await apiPut<User>(`/admin/v1/users/${id}/status`, { status });
    message.success('用户状态已更新');
    await loadUsers();
  }

  useEffect(() => {
    loadUsers();
  }, []);

  return (
    <>
      <PageHeader title="用户管理" description="管理普通用户、精英用户、创作者预留、会员预留、原力等级和风控状态。" />
      <Card>
        <Table<User>
          rowKey="id"
          loading={loading}
          columns={[
            { title: '昵称', dataIndex: 'nickname' },
            { title: '手机号', dataIndex: 'phone' },
            { title: '身份', dataIndex: 'userType', render: (value) => <Tag>{value}</Tag> },
            { title: '精英', dataIndex: 'eliteStatus', render: (value) => <Tag>{value}</Tag> },
            { title: '创作者', dataIndex: 'creatorStatus', render: (value) => <Tag>{value}</Tag> },
            { title: '会员', dataIndex: 'membershipLevel' },
            { title: '原力等级', dataIndex: 'forceLevel' },
            { title: '原力点', dataIndex: 'forcePoints' },
            { title: '帖子', dataIndex: 'postCount' },
            { title: '互学', dataIndex: 'learningArticleCount' },
            { title: '状态', dataIndex: 'status', render: (value) => <Tag color={value === 'ACTIVE' ? 'green' : 'red'}>{value}</Tag> },
            {
              title: '操作',
              render: (_, record) => (
                <Space>
                  <Button size="small" onClick={() => updateStatus(record.id, 'ACTIVE')}>启用</Button>
                  <Button size="small" danger onClick={() => updateStatus(record.id, 'DISABLED')}>禁用</Button>
                </Space>
              ),
            },
          ]}
          dataSource={users}
        />
      </Card>
    </>
  );
}
