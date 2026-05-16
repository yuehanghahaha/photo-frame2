import { BookOutlined, CameraOutlined, CommentOutlined, UserAddOutlined } from '@ant-design/icons';
import { Card, Col, Row, Table, Tag } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet } from '../api/client';
import MetricCard from '../components/MetricCard';
import PageHeader from '../components/PageHeader';

type DashboardData = {
  newUsers: number;
  exports: number;
  posts: number;
  pendingReports: number;
  templates: number;
  learningArticles: number;
};

const columns = [
  { title: '模块', dataIndex: 'module' },
  { title: '状态', dataIndex: 'status', render: (value: string) => <Tag color="green">{value}</Tag> },
  { title: '说明', dataIndex: 'note' },
];

export default function DashboardPage() {
  const [dashboard, setDashboard] = useState<DashboardData>({
    newUsers: 0,
    exports: 0,
    posts: 0,
    pendingReports: 0,
    templates: 0,
    learningArticles: 0,
  });

  useEffect(() => {
    apiGet<DashboardData>('/admin/v1/dashboard').then(setDashboard);
  }, []);

  return (
    <>
      <PageHeader title="仪表盘" description="查看人间留影铺当前运营和系统状态。" />
      <Row gutter={[16, 16]}>
        <Col span={6}><MetricCard title="新增用户" value={dashboard.newUsers} icon={<UserAddOutlined />} /></Col>
        <Col span={6}><MetricCard title="留影导出" value={dashboard.exports} icon={<CameraOutlined />} /></Col>
        <Col span={6}><MetricCard title="社区发帖" value={dashboard.posts} icon={<CommentOutlined />} /></Col>
        <Col span={6}><MetricCard title="互学文章" value={dashboard.learningArticles} icon={<BookOutlined />} /></Col>
      </Row>
      <Card title="工程模块状态" className="section-card">
        <Table
          rowKey="module"
          pagination={false}
          columns={columns}
          dataSource={[
            { module: '模板系统', status: '开发中', note: `已接入 ${dashboard.templates} 个模板，设计器字段持续完善` },
            { module: '社区系统', status: '开发中', note: `帖子和举报已入库，待处理举报 ${dashboard.pendingReports} 条` },
            { module: '互学系统', status: '开发中', note: '文章发布、分类和投稿审核接口已接通' },
            { module: '统计中心', status: '开发中', note: '已接入 export_events，趋势和漏斗图继续细化' },
          ]}
        />
      </Card>
    </>
  );
}
