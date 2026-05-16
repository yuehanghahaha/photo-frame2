import { Button, Card, Space, Tabs, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, apiPost, apiPut, type PageResult } from '../api/client';
import type { CommunityPost, PostComment, Report } from '../api/types';
import PageHeader from '../components/PageHeader';

export default function CommunityPage() {
  const [posts, setPosts] = useState<CommunityPost[]>([]);
  const [comments, setComments] = useState<PostComment[]>([]);
  const [reports, setReports] = useState<Report[]>([]);
  const [loading, setLoading] = useState(false);

  async function loadAll() {
    setLoading(true);
    try {
      const [postPage, commentPage, reportPage] = await Promise.all([
        apiGet<PageResult<CommunityPost>>('/admin/v1/community/posts', { page: 1, size: 50 }),
        apiGet<PageResult<PostComment>>('/admin/v1/community/comments', { page: 1, size: 50 }),
        apiGet<PageResult<Report>>('/admin/v1/community/reports', { page: 1, size: 50 }),
      ]);
      setPosts(postPage.records ?? []);
      setComments(commentPage.records ?? []);
      setReports(reportPage.records ?? []);
    } finally {
      setLoading(false);
    }
  }

  async function updatePostStatus(id: number, status: string) {
    await apiPut<CommunityPost>(`/admin/v1/community/posts/${id}/status`, { status });
    message.success('帖子状态已更新');
    await loadAll();
  }

  async function updateCommentStatus(id: number, status: string) {
    await apiPut<PostComment>(`/admin/v1/community/comments/${id}/status`, { status });
    message.success('评论状态已更新');
    await loadAll();
  }

  async function handleReport(id: number) {
    await apiPost<Report>(`/admin/v1/community/reports/${id}/handle`, {
      status: 'HANDLED',
      handleNote: '后台已处理',
    });
    message.success('举报已处理');
    await loadAll();
  }

  useEffect(() => {
    loadAll();
  }, []);

  return (
    <>
      <PageHeader title="社区管理" description="管理帖子、评论、视频、举报和关注流相关运营动作。" />
      <Card>
        <Tabs
          items={[
            { key: 'posts', label: '帖子', children: <PostTable loading={loading} data={posts} onStatus={updatePostStatus} /> },
            { key: 'comments', label: '评论', children: <CommentTable loading={loading} data={comments} onStatus={updateCommentStatus} /> },
            { key: 'reports', label: '举报', children: <ReportTable loading={loading} data={reports} onHandle={handleReport} /> },
          ]}
        />
      </Card>
    </>
  );
}

function PostTable({
  data,
  loading,
  onStatus,
}: {
  data: CommunityPost[];
  loading: boolean;
  onStatus: (id: number, status: string) => Promise<void>;
}) {
  return (
    <Table<CommunityPost>
      rowKey="id"
      loading={loading}
      columns={[
        { title: '内容', dataIndex: 'content', ellipsis: true },
        { title: '类型', dataIndex: 'postType', width: 90 },
        { title: '状态', dataIndex: 'status', width: 120, render: (value) => <Tag>{value}</Tag> },
        { title: '浏览', dataIndex: 'viewCount', width: 90 },
        { title: '点赞', dataIndex: 'likeCount', width: 90 },
        { title: '评论', dataIndex: 'commentCount', width: 90 },
        { title: '举报', dataIndex: 'reportCount', width: 90 },
        {
          title: '操作',
          width: 180,
          render: (_, record) => (
            <Space>
              <Button size="small" onClick={() => onStatus(record.id, 'PUBLISHED')}>恢复</Button>
              <Button size="small" danger onClick={() => onStatus(record.id, 'HIDDEN')}>隐藏</Button>
            </Space>
          ),
        },
      ]}
      dataSource={data}
    />
  );
}

function CommentTable({
  data,
  loading,
  onStatus,
}: {
  data: PostComment[];
  loading: boolean;
  onStatus: (id: number, status: string) => Promise<void>;
}) {
  return (
    <Table<PostComment>
      rowKey="id"
      loading={loading}
      columns={[
        { title: '内容', dataIndex: 'content', ellipsis: true },
        { title: '帖子', dataIndex: 'postId', width: 100 },
        { title: '状态', dataIndex: 'status', width: 120, render: (value) => <Tag>{value}</Tag> },
        { title: '点赞', dataIndex: 'likeCount', width: 90 },
        { title: '举报', dataIndex: 'reportCount', width: 90 },
        {
          title: '操作',
          width: 180,
          render: (_, record) => (
            <Space>
              <Button size="small" onClick={() => onStatus(record.id, 'VISIBLE')}>显示</Button>
              <Button size="small" danger onClick={() => onStatus(record.id, 'HIDDEN')}>隐藏</Button>
            </Space>
          ),
        },
      ]}
      dataSource={data}
    />
  );
}

function ReportTable({
  data,
  loading,
  onHandle,
}: {
  data: Report[];
  loading: boolean;
  onHandle: (id: number) => Promise<void>;
}) {
  return (
    <Table<Report>
      rowKey="id"
      loading={loading}
      columns={[
        { title: '对象', render: (_, record) => `${record.targetType} #${record.targetId}` },
        { title: '原因', dataIndex: 'reason' },
        { title: '说明', dataIndex: 'description', ellipsis: true },
        { title: '状态', dataIndex: 'status', render: (value) => <Tag color={value === 'PENDING' ? 'orange' : 'green'}>{value}</Tag> },
        { title: '创建时间', dataIndex: 'createdAt' },
        {
          title: '操作',
          width: 120,
          render: (_, record) => <Button size="small" disabled={record.status !== 'PENDING'} onClick={() => onHandle(record.id)}>处理</Button>,
        },
      ]}
      dataSource={data}
    />
  );
}
