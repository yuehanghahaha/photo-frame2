import { Card, Col, Row, Statistic, Table, Tag } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, type PageResult } from '../api/client';
import type { ExportEvent } from '../api/types';
import PageHeader from '../components/PageHeader';

type OverviewCard = {
  title: string;
  value: number;
};

type ErrorRank = {
  code: string;
  count: number;
};

type Overview = {
  cards: OverviewCard[];
  errorRanking: ErrorRank[];
};

export default function StatisticsPage() {
  const [overview, setOverview] = useState<Overview>({ cards: [], errorRanking: [] });
  const [exports, setExports] = useState<ExportEvent[]>([]);

  useEffect(() => {
    apiGet<Overview>('/admin/v1/statistics/overview').then(setOverview);
    apiGet<PageResult<ExportEvent>>('/admin/v1/export-events', { page: 1, size: 30 }).then((page) => setExports(page.records ?? []));
  }, []);

  return (
    <>
      <PageHeader title="数据统计中心" description="覆盖留影导出、模板热度、社区互动、互学内容、用户增长和错误码。" />
      <Row gutter={[16, 16]}>
        {overview.cards.map((item) => (
          <Col span={6} key={item.title}>
            <Card>
              <Statistic title={item.title} value={item.value} />
            </Card>
          </Col>
        ))}
      </Row>
      <Row gutter={[16, 16]} className="section-card">
        <Col span={12}>
          <Card title="导出趋势">已接入 export_events 台账，下一步按日聚合绘制趋势图。</Card>
        </Col>
        <Col span={12}>
          <Card title="模板漏斗">曝光 {'>'} 点击 {'>'} 导入 {'>'} 导出。</Card>
        </Col>
      </Row>
      <Card title="最近导出事件" className="section-card">
        <Table<ExportEvent>
          rowKey="id"
          columns={[
            { title: '模板', dataIndex: 'templateId', width: 100 },
            { title: '输入', dataIndex: 'inputFormat', width: 90 },
            { title: '输出', dataIndex: 'outputFormat', width: 90 },
            { title: '质量', dataIndex: 'jpegQuality', width: 90 },
            { title: '批次', render: (_, record) => `${record.batchIndex}/${record.batchSize}`, width: 90 },
            { title: '耗时', dataIndex: 'durationMs', width: 100, render: (value?: number) => value ? `${value}ms` : '-' },
            { title: '设备', dataIndex: 'deviceModel' },
            { title: '结果', dataIndex: 'success', width: 100, render: (value: boolean) => <Tag color={value ? 'green' : 'red'}>{value ? '成功' : '失败'}</Tag> },
            { title: '错误码', dataIndex: 'errorCode', width: 150 },
          ]}
          dataSource={exports}
        />
      </Card>
      <Card title="错误码排行" className="section-card">
        <Table<ErrorRank>
          rowKey="code"
          pagination={false}
          columns={[
            { title: '错误码', dataIndex: 'code' },
            { title: '次数', dataIndex: 'count' },
          ]}
          dataSource={overview.errorRanking}
        />
      </Card>
    </>
  );
}
