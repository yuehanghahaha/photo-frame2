import { Card, Col, Row, Statistic, Table, Tag } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet } from '../api/client';
import type { RateLimitOverview, RateLimitRule } from '../api/types';
import PageHeader from '../components/PageHeader';

const fallbackOverview: RateLimitOverview = {
  enabled: false,
  localFallbackEnabled: false,
  redisAvailable: false,
  localCounterSize: 0,
  rules: [],
};

export default function RateLimitPage() {
  const [overview, setOverview] = useState<RateLimitOverview>(fallbackOverview);
  const [loading, setLoading] = useState(false);

  async function load() {
    setLoading(true);
    try {
      setOverview(await apiGet<RateLimitOverview>('/admin/v1/security/rate-limits'));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <>
      <PageHeader title="限流观察" description="查看验证码、登录、上传、社区互动和后台写操作的限流规则与 Redis 状态。" />
      <Row gutter={[16, 16]}>
        <Col span={6}>
          <Card>
            <Statistic title="限流开关" value={overview.enabled ? '已开启' : '已关闭'} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="Redis 状态" value={overview.redisAvailable ? '可用' : '不可用'} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="本地降级" value={overview.localFallbackEnabled ? '允许' : '关闭'} />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic title="本地计数器" value={overview.localCounterSize} />
          </Card>
        </Col>
      </Row>
      <Card title="规则列表" className="section-card">
        <Table<RateLimitRule>
          loading={loading}
          rowKey="name"
          dataSource={overview.rules}
          columns={[
            { title: '规则', dataIndex: 'name' },
            { title: '窗口', dataIndex: 'windowSeconds', width: 120, render: (value: number) => `${value}s` },
            { title: '上限', dataIndex: 'limit', width: 120 },
            {
              title: '命中',
              width: 120,
              render: (_, rule) => overview.stats?.[rule.name]?.hits ?? 0,
            },
            {
              title: '拦截',
              width: 120,
              render: (_, rule) => {
                const blocked = overview.stats?.[rule.name]?.blocked ?? 0;
                return <Tag color={blocked > 0 ? 'red' : 'default'}>{blocked}</Tag>;
              },
            },
            {
              title: '状态',
              width: 120,
              render: () => <Tag color={overview.enabled ? 'green' : 'default'}>{overview.enabled ? '生效' : '关闭'}</Tag>,
            },
          ]}
        />
      </Card>
    </>
  );
}
