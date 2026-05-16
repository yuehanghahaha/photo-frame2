import { Button, Card, Form, Input, Typography, message } from 'antd';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiPost, setAdminTokens } from '../api/client';

type LoginResponse = {
  adminId: number;
  username: string;
  displayName: string;
  accessToken: string;
  refreshToken: string;
};

export default function LoginPage() {
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  async function login(values: { username: string; password: string }) {
    setLoading(true);
    try {
      const response = await apiPost<LoginResponse>('/admin/v1/auth/login', values);
      setAdminTokens(response.accessToken, response.refreshToken);
      message.success(`欢迎回来，${response.displayName || response.username}`);
      navigate('/dashboard', { replace: true });
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-shell">
      <Card className="login-card">
        <div className="login-brand">
          <div className="brand-mark">留</div>
          <div>
            <Typography.Title level={3} className="brand-title">
              人间留影铺
            </Typography.Title>
            <Typography.Text type="secondary">运营后台登录</Typography.Text>
          </div>
        </div>
        <Form layout="vertical" onFinish={login} initialValues={{ username: 'admin' }}>
          <Form.Item label="管理员账号" name="username" rules={[{ required: true, message: '请输入管理员账号' }]}>
            <Input placeholder="admin" autoComplete="username" />
          </Form.Item>
          <Form.Item label="密码" name="password" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password placeholder="开发期可用 admin123456" autoComplete="current-password" />
          </Form.Item>
          <Button type="primary" htmlType="submit" loading={loading} block>
            登录
          </Button>
        </Form>
      </Card>
    </div>
  );
}
