import { Button, Card, Form, InputNumber, Space, Switch, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, apiPut } from '../api/client';
import type { AppConfig } from '../api/types';
import PageHeader from '../components/PageHeader';

type SettingsForm = {
  batchLimit: number;
  jpegQuality: number;
  pngEnabled: boolean;
  communityImageMaxCount: number;
  communityImageMaxSizeMb: number;
  communityVideoMaxDurationSeconds: number;
};

export default function SettingsPage() {
  const [configs, setConfigs] = useState<AppConfig[]>([]);
  const [saving, setSaving] = useState(false);
  const [form] = Form.useForm<SettingsForm>();

  async function loadConfigs() {
    const next = await apiGet<AppConfig[]>('/admin/v1/system-config');
    setConfigs(next);
    form.setFieldsValue({
      batchLimit: numberValue(next, 'batch.limit', 10),
      jpegQuality: numberValue(next, 'export.jpeg.defaultQuality', 95),
      pngEnabled: booleanValue(next, 'export.png.enabled', true),
      communityImageMaxCount: numberValue(next, 'community.image.maxCount', 9),
      communityImageMaxSizeMb: numberValue(next, 'community.image.maxSizeMb', 50),
      communityVideoMaxDurationSeconds: numberValue(next, 'community.video.maxDurationSeconds', 120),
    });
  }

  async function saveConfigs() {
    const values = await form.validateFields();
    setSaving(true);
    try {
      await Promise.all([
        saveConfig('batch.limit', values.batchLimit, 'NUMBER'),
        saveConfig('export.jpeg.defaultQuality', values.jpegQuality, 'NUMBER'),
        saveConfig('export.png.enabled', values.pngEnabled, 'BOOLEAN'),
        saveConfig('community.image.maxCount', values.communityImageMaxCount, 'NUMBER'),
        saveConfig('community.image.maxSizeMb', values.communityImageMaxSizeMb, 'NUMBER'),
        saveConfig('community.video.maxDurationSeconds', values.communityVideoMaxDurationSeconds, 'NUMBER'),
      ]);
      message.success('系统配置已保存');
      await loadConfigs();
    } finally {
      setSaving(false);
    }
  }

  useEffect(() => {
    loadConfigs();
  }, []);

  return (
    <>
      <PageHeader title="系统配置" description="集中配置批量上限、图片限制、视频限制、PNG 输出和内容审核开关。" />
      <Card
        title="关键配置"
        extra={<Button type="primary" loading={saving} onClick={saveConfigs}>保存配置</Button>}
      >
        <Form layout="vertical" form={form}>
          <Space size={24} wrap>
            <Form.Item label="单次批量处理上限" name="batchLimit" rules={[{ required: true }]}>
              <InputNumber min={1} max={10} />
            </Form.Item>
            <Form.Item label="默认 JPEG 质量" name="jpegQuality" rules={[{ required: true }]}>
              <InputNumber min={70} max={100} />
            </Form.Item>
            <Form.Item label="开放 PNG 输出" name="pngEnabled" valuePropName="checked">
              <Switch />
            </Form.Item>
            <Form.Item label="社区图片数量上限" name="communityImageMaxCount" rules={[{ required: true }]}>
              <InputNumber min={1} max={9} />
            </Form.Item>
            <Form.Item label="社区单图上限 MB" name="communityImageMaxSizeMb" rules={[{ required: true }]}>
              <InputNumber min={1} max={50} />
            </Form.Item>
            <Form.Item label="社区视频时长秒" name="communityVideoMaxDurationSeconds" rules={[{ required: true }]}>
              <InputNumber min={10} max={120} />
            </Form.Item>
          </Space>
        </Form>
      </Card>
      <Card title="配置台账" className="section-card">
        <Table<AppConfig>
          rowKey="configKey"
          dataSource={configs}
          columns={[
            { title: '键', dataIndex: 'configKey' },
            { title: '值', dataIndex: 'configValue' },
            { title: '类型', dataIndex: 'valueType', render: (value) => <Tag>{value}</Tag> },
            { title: '客户端可见', dataIndex: 'visibleToClient', render: (value) => <Tag color={value ? 'green' : 'default'}>{value ? '是' : '否'}</Tag> },
            { title: '说明', dataIndex: 'description' },
          ]}
        />
      </Card>
    </>
  );
}

async function saveConfig(configKey: string, value: number | boolean, valueType: string) {
  await apiPut<AppConfig>(`/admin/v1/system-config/${configKey}`, {
    configValue: String(value),
    valueType,
  });
}

function numberValue(configs: AppConfig[], key: string, fallback: number) {
  const match = configs.find((item) => item.configKey === key);
  const value = Number(match?.configValue);
  return Number.isFinite(value) ? value : fallback;
}

function booleanValue(configs: AppConfig[], key: string, fallback: boolean) {
  const match = configs.find((item) => item.configKey === key);
  if (!match) return fallback;
  return match.configValue === 'true';
}
