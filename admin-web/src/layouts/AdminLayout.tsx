import {
  BarChartOutlined,
  BookOutlined,
  CameraOutlined,
  CommentOutlined,
  ControlOutlined,
  DashboardOutlined,
  FileImageOutlined,
  SafetyCertificateOutlined,
  TeamOutlined,
  ThunderboltOutlined,
} from '@ant-design/icons';
import { Button, Layout, Menu, Space, Tag, Typography } from 'antd';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import { clearAdminTokens, hasDevAdminIdentity } from '../api/client';

const { Header, Sider, Content } = Layout;

const items = [
  { key: '/dashboard', icon: <DashboardOutlined />, label: '仪表盘' },
  { key: '/statistics', icon: <BarChartOutlined />, label: '数据统计' },
  { key: '/templates', icon: <CameraOutlined />, label: '模板管理' },
  { key: '/community', icon: <CommentOutlined />, label: '社区管理' },
  { key: '/learning', icon: <BookOutlined />, label: '互学管理' },
  { key: '/users', icon: <TeamOutlined />, label: '用户管理' },
  { key: '/files', icon: <FileImageOutlined />, label: '文件台账' },
  { key: '/security', icon: <SafetyCertificateOutlined />, label: '权限审计' },
  { key: '/rate-limits', icon: <ThunderboltOutlined />, label: '限流观察' },
  { key: '/settings', icon: <ControlOutlined />, label: '系统配置' },
];

export default function AdminLayout() {
  const location = useLocation();
  const navigate = useNavigate();
  const isDevIdentity = hasDevAdminIdentity();

  function logout() {
    clearAdminTokens();
    navigate('/login', { replace: true });
  }

  return (
    <Layout className="admin-shell">
      <Sider width={224} theme="light" className="admin-sider">
        <div className="brand">
          <div className="brand-mark">留</div>
          <div>
            <Typography.Title level={5} className="brand-title">
              人间留影铺
            </Typography.Title>
            <Typography.Text type="secondary">运营后台</Typography.Text>
          </div>
        </div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={items}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header className="admin-header">
          <Typography.Text strong>企业级摄影生态管理台</Typography.Text>
          <Space>
            <Tag color={isDevIdentity ? 'processing' : 'success'}>{isDevIdentity ? 'DEV' : 'ADMIN'}</Tag>
            <Button size="small" onClick={logout}>
              退出
            </Button>
          </Space>
        </Header>
        <Content className="admin-content">
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
