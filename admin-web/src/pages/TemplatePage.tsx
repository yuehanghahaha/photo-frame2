import {
  Button,
  Card,
  Col,
  Divider,
  Drawer,
  Form,
  Input,
  InputNumber,
  Modal,
  Row,
  Select,
  Slider,
  Space,
  Switch,
  Table,
  Tag,
  Typography,
  message,
} from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, apiPost, apiPut, type PageResult } from '../api/client';
import type { FrameTemplate, FrameTemplateVersion } from '../api/types';
import PageHeader from '../components/PageHeader';

type DesignerValues = {
  backgroundColor: string;
  frameColor: string;
  textColor: string;
  accentColor: string;
  sidePadding: number;
  bottomPadding: number;
  imageRadius: number;
  textScale: number;
  iconScale: number;
  showExif: boolean;
  showBrand: boolean;
  titleText: string;
  subtitleText: string;
  showWatermark: boolean;
  watermarkText: string;
  watermarkOpacity: number;
  showDecorativeLine: boolean;
  decorativeLineWidth: number;
  showLogo: boolean;
  logoText: string;
  logoX: number;
  logoY: number;
  defaultFormat: 'JPEG' | 'PNG';
  jpegQuality: number;
};

const defaultDesignerValues: DesignerValues = {
  backgroundColor: '#f7f3ea',
  frameColor: '#ffffff',
  textColor: '#26231f',
  accentColor: '#8a6f47',
  sidePadding: 6,
  bottomPadding: 16,
  imageRadius: 6,
  textScale: 1,
  iconScale: 1,
  showExif: true,
  showBrand: true,
  titleText: '人间留影铺',
  subtitleText: 'JPEG / PNG  高质量导出',
  showWatermark: true,
  watermarkText: 'RJLP',
  watermarkOpacity: 18,
  showDecorativeLine: true,
  decorativeLineWidth: 2,
  showLogo: true,
  logoText: 'LOGO',
  logoX: 8,
  logoY: 8,
  defaultFormat: 'JPEG',
  jpegQuality: 95,
};

export default function TemplatePage() {
  const [loading, setLoading] = useState(false);
  const [templates, setTemplates] = useState<FrameTemplate[]>([]);
  const [open, setOpen] = useState(false);
  const [designerOpen, setDesignerOpen] = useState(false);
  const [editingTemplate, setEditingTemplate] = useState<FrameTemplate | null>(null);
  const [designerValues, setDesignerValues] = useState<DesignerValues>(defaultDesignerValues);
  const [designerHistory, setDesignerHistory] = useState<DesignerValues[]>([]);
  const [designerFuture, setDesignerFuture] = useState<DesignerValues[]>([]);
  const [savingDesigner, setSavingDesigner] = useState(false);
  const [form] = Form.useForm();
  const [designerForm] = Form.useForm<DesignerValues>();

  async function loadTemplates() {
    setLoading(true);
    try {
      const page = await apiGet<PageResult<FrameTemplate>>('/admin/v1/templates', { page: 1, size: 50 });
      setTemplates(page.records ?? []);
    } finally {
      setLoading(false);
    }
  }

  async function createTemplate() {
    const values = await form.validateFields();
    await apiPost<FrameTemplate>('/admin/v1/templates', {
      ...values,
      tagsJson: '[]',
      templateJson: JSON.stringify(buildTemplateJson(defaultDesignerValues)),
    });
    message.success('模板已创建');
    setOpen(false);
    form.resetFields();
    await loadTemplates();
  }

  async function openDesigner(record: FrameTemplate) {
    setEditingTemplate(record);
    setDesignerOpen(true);
    let nextValues = defaultDesignerValues;
    try {
      const version = await apiGet<FrameTemplateVersion>(`/admin/v1/templates/${record.id}/latest-version`);
      nextValues = parseDesignerJson(version.templateJson);
    } catch {
      nextValues = defaultDesignerValues;
    }
    designerForm.setFieldsValue(nextValues);
    setDesignerValues(nextValues);
    setDesignerHistory([]);
    setDesignerFuture([]);
  }

  function updateDesignerValues(nextValues: DesignerValues) {
    setDesignerHistory((history) => [...history.slice(-20), designerValues]);
    setDesignerFuture([]);
    setDesignerValues(nextValues);
  }

  function undoDesigner() {
    const previous = designerHistory[designerHistory.length - 1];
    if (!previous) return;
    setDesignerFuture((future) => [designerValues, ...future]);
    setDesignerHistory((history) => history.slice(0, -1));
    setDesignerValues(previous);
    designerForm.setFieldsValue(previous);
  }

  function redoDesigner() {
    const next = designerFuture[0];
    if (!next) return;
    setDesignerHistory((history) => [...history, designerValues]);
    setDesignerFuture((future) => future.slice(1));
    setDesignerValues(next);
    designerForm.setFieldsValue(next);
  }

  async function saveDesigner() {
    if (!editingTemplate) {
      return;
    }
    const values = await designerForm.validateFields();
    setSavingDesigner(true);
    try {
      await apiPut<FrameTemplate>(`/admin/v1/templates/${editingTemplate.id}`, {
        name: editingTemplate.name,
        categoryCode: editingTemplate.categoryCode,
        description: editingTemplate.description,
        coverUrl: editingTemplate.coverUrl ?? '',
        previewUrl: editingTemplate.previewUrl ?? '',
        tagsJson: editingTemplate.tagsJson ?? '[]',
        status: editingTemplate.status,
        manualHot: editingTemplate.manualHot,
        sortOrder: editingTemplate.sortOrder ?? 0,
        hotMode: editingTemplate.hotMode ?? 'AUTO',
        templateJson: JSON.stringify(buildTemplateJson(values), null, 2),
      });
      message.success('设计器已保存为新版本');
      setDesignerOpen(false);
      await loadTemplates();
    } finally {
      setSavingDesigner(false);
    }
  }

  async function publishTemplate(id: number) {
    await apiPost<FrameTemplate>(`/admin/v1/templates/${id}/publish`);
    message.success('模板已发布');
    await loadTemplates();
  }

  async function unpublishTemplate(id: number) {
    await apiPost<FrameTemplate>(`/admin/v1/templates/${id}/unpublish`);
    message.success('模板已下架');
    await loadTemplates();
  }

  async function pinTemplate(id: number) {
    await apiPut<FrameTemplate>(`/admin/v1/templates/${id}/hot`, { manualHot: true, hotMode: 'MANUAL', sortOrder: 1 });
    message.success('已设为人工热门');
    await loadTemplates();
  }

  useEffect(() => {
    loadTemplates();
  }, []);

  return (
    <>
      <PageHeader title="模板管理" description="创建边框模板、维护可视化设计参数，并管理热门策略与发布状态。" />
      <Card
        extra={
          <Space>
            <Button>热门策略</Button>
            <Button type="primary" onClick={() => setOpen(true)}>
              新建模板
            </Button>
          </Space>
        }
      >
        <Table
          loading={loading}
          rowKey="id"
          columns={[
            { title: '模板名称', dataIndex: 'name' },
            { title: '分类', dataIndex: 'categoryCode' },
            { title: '状态', dataIndex: 'status', render: (value: string) => <Tag>{value}</Tag> },
            { title: '使用次数', dataIndex: 'usageCount' },
            { title: '收藏', dataIndex: 'favoriteCount' },
            {
              title: '热门',
              dataIndex: 'manualHot',
              render: (value: boolean) => <Tag color={value ? 'gold' : 'default'}>{value ? '人工' : '自动'}</Tag>,
            },
            {
              title: '操作',
              render: (_, record) => (
                <Space>
                  <Button size="small" onClick={() => openDesigner(record)}>
                    设计器
                  </Button>
                  <Button size="small" onClick={() => pinTemplate(record.id)}>
                    热门
                  </Button>
                  <Button size="small" type="link" onClick={() => publishTemplate(record.id)}>
                    发布
                  </Button>
                  <Button size="small" danger onClick={() => unpublishTemplate(record.id)}>
                    下架
                  </Button>
                </Space>
              ),
            },
          ]}
          dataSource={templates}
        />
      </Card>
      <Modal title="新建模板" open={open} onOk={createTemplate} onCancel={() => setOpen(false)}>
        <Form layout="vertical" form={form} initialValues={{ categoryCode: 'minimal' }}>
          <Form.Item label="模板编码" name="code" rules={[{ required: true }]}>
            <Input placeholder="minimal-paper-white" />
          </Form.Item>
          <Form.Item label="模板名称" name="name" rules={[{ required: true }]}>
            <Input placeholder="素纸留白" />
          </Form.Item>
          <Form.Item label="分类编码" name="categoryCode" rules={[{ required: true }]}>
            <Input placeholder="minimal" />
          </Form.Item>
          <Form.Item label="简介" name="description">
            <Input.TextArea rows={3} placeholder="给运营同学看的模板定位说明" />
          </Form.Item>
        </Form>
      </Modal>
      <Drawer
        width={980}
        title={editingTemplate ? `模板设计器 · ${editingTemplate.name}` : '模板设计器'}
        open={designerOpen}
        onClose={() => setDesignerOpen(false)}
        extra={
          <Space>
            <Button disabled={designerHistory.length === 0} onClick={undoDesigner}>撤销</Button>
            <Button disabled={designerFuture.length === 0} onClick={redoDesigner}>重做</Button>
            <Button onClick={() => setDesignerOpen(false)}>取消</Button>
            <Button type="primary" loading={savingDesigner} onClick={saveDesigner}>
              保存新版本
            </Button>
          </Space>
        }
      >
        <Row gutter={24}>
          <Col xs={24} lg={11}>
            <DesignerPreview values={designerValues} templateName={editingTemplate?.name ?? '边框模板'} />
          </Col>
          <Col xs={24} lg={13}>
            <Form
              layout="vertical"
              form={designerForm}
              initialValues={defaultDesignerValues}
              onValuesChange={(_, allValues) => updateDesignerValues({ ...defaultDesignerValues, ...allValues })}
            >
              <Typography.Title level={5}>画布与边框</Typography.Title>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="背景色" name="backgroundColor">
                    <Input type="color" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="照片底色" name="frameColor">
                    <Input type="color" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="文字色" name="textColor">
                    <Input type="color" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="点缀色" name="accentColor">
                    <Input type="color" />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item label={`左右留白 ${designerValues.sidePadding}%`} name="sidePadding">
                <Slider min={2} max={18} />
              </Form.Item>
              <Form.Item label={`底部留白 ${designerValues.bottomPadding}%`} name="bottomPadding">
                <Slider min={8} max={34} />
              </Form.Item>
              <Form.Item label={`照片圆角 ${designerValues.imageRadius}px`} name="imageRadius">
                <Slider min={0} max={24} />
              </Form.Item>

              <Divider />
              <Typography.Title level={5}>文字与标识</Typography.Title>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="主标题" name="titleText">
                    <Input maxLength={24} />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="副标题" name="subtitleText">
                    <Input maxLength={40} />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item label={`文字大小 ${designerValues.textScale.toFixed(1)}x`} name="textScale">
                <Slider min={0.7} max={1.6} step={0.1} />
              </Form.Item>
              <Form.Item label={`图标大小 ${designerValues.iconScale.toFixed(1)}x`} name="iconScale">
                <Slider min={0.7} max={1.6} step={0.1} />
              </Form.Item>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="显示 EXIF 区" name="showExif" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="显示品牌文字" name="showBrand" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
              </Row>

              <Divider />
              <Typography.Title level={5}>图层</Typography.Title>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="显示水印" name="showWatermark" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="显示装饰线" name="showDecorativeLine" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item label="水印文字" name="watermarkText">
                <Input maxLength={18} />
              </Form.Item>
              <Form.Item label={`水印透明度 ${designerValues.watermarkOpacity}%`} name="watermarkOpacity">
                <Slider min={5} max={45} />
              </Form.Item>
              <Form.Item label={`装饰线粗细 ${designerValues.decorativeLineWidth}px`} name="decorativeLineWidth">
                <Slider min={1} max={8} />
              </Form.Item>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="显示 Logo 占位" name="showLogo" valuePropName="checked">
                    <Switch />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="Logo 文案" name="logoText">
                    <Input maxLength={12} />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item label={`Logo X ${designerValues.logoX}%`} name="logoX">
                <Slider min={0} max={80} />
              </Form.Item>
              <Form.Item label={`Logo Y ${designerValues.logoY}%`} name="logoY">
                <Slider min={0} max={80} />
              </Form.Item>

              <Divider />
              <Typography.Title level={5}>导出默认值</Typography.Title>
              <Row gutter={12}>
                <Col span={12}>
                  <Form.Item label="默认格式" name="defaultFormat">
                    <Select
                      options={[
                        { label: 'JPEG', value: 'JPEG' },
                        { label: 'PNG', value: 'PNG' },
                      ]}
                    />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item label="JPEG 默认质量" name="jpegQuality">
                    <InputNumber min={70} max={100} style={{ width: '100%' }} />
                  </Form.Item>
                </Col>
              </Row>
            </Form>
          </Col>
        </Row>
      </Drawer>
    </>
  );
}

function DesignerPreview({ values, templateName }: { values: DesignerValues; templateName: string }) {
  const sidePadding = `${values.sidePadding}%`;
  const bottomPadding = `${values.bottomPadding}%`;

  return (
    <Card>
      <Typography.Title level={5}>{templateName}</Typography.Title>
      <div
        style={{
          background: values.backgroundColor,
          borderRadius: 8,
          padding: `${sidePadding} ${sidePadding} ${bottomPadding}`,
          minHeight: 520,
          border: `1px solid ${values.accentColor}33`,
          transition: 'all 180ms ease',
        }}
      >
        <div
          style={{
            height: 330,
            borderRadius: values.imageRadius,
            background:
              'linear-gradient(135deg, rgba(86,97,96,0.95), rgba(152,140,120,0.78)), radial-gradient(circle at 70% 20%, rgba(255,255,255,0.45), transparent 32%)',
            boxShadow: `0 12px 26px ${values.accentColor}26`,
            border: `8px solid ${values.frameColor}`,
            transition: 'all 180ms ease',
            position: 'relative',
            overflow: 'hidden',
          }}
        >
          {values.showWatermark && (
            <span
              style={{
                position: 'absolute',
                right: 18,
                bottom: 14,
                color: '#ffffff',
                fontSize: 22,
                fontWeight: 600,
                opacity: values.watermarkOpacity / 100,
                letterSpacing: 2,
              }}
            >
              {values.watermarkText || 'RJLP'}
            </span>
          )}
          {values.showLogo && (
            <span
              style={{
                position: 'absolute',
                left: `${values.logoX}%`,
                top: `${values.logoY}%`,
                color: '#ffffff',
                border: '1px solid rgba(255,255,255,0.75)',
                borderRadius: 6,
                padding: '4px 8px',
                fontSize: 12,
                fontWeight: 600,
                background: 'rgba(0,0,0,0.18)',
              }}
            >
              {values.logoText || 'LOGO'}
            </span>
          )}
        </div>
        {values.showDecorativeLine && (
          <div
            style={{
              height: values.decorativeLineWidth,
              marginTop: 16,
              width: '38%',
              background: values.accentColor,
              opacity: 0.55,
              borderRadius: 999,
            }}
          />
        )}
        <div style={{ display: 'flex', justifyContent: 'space-between', gap: 18, marginTop: 18, color: values.textColor }}>
          <div>
            {values.showBrand && (
              <Typography.Text style={{ color: values.accentColor, fontSize: 12 * values.iconScale }}>人间留影铺</Typography.Text>
            )}
            <Typography.Title level={4} style={{ margin: '4px 0 0', color: values.textColor, fontSize: 22 * values.textScale }}>
              {values.titleText || '人间留影铺'}
            </Typography.Title>
            <Typography.Text style={{ color: `${values.textColor}AA`, fontSize: 13 * values.textScale }}>
              {values.subtitleText || 'JPEG / PNG  高质量导出'}
            </Typography.Text>
          </div>
          {values.showExif && (
            <div style={{ textAlign: 'right', minWidth: 118, color: `${values.textColor}AA`, fontSize: 12 * values.textScale }}>
              <div>35mm</div>
              <div>f/2.8 · 1/250</div>
              <div>{values.defaultFormat} · {values.jpegQuality}</div>
            </div>
          )}
        </div>
      </div>
    </Card>
  );
}

function parseDesignerJson(templateJson?: string): DesignerValues {
  if (!templateJson) {
    return defaultDesignerValues;
  }
  try {
    const parsed = JSON.parse(templateJson);
    return {
      ...defaultDesignerValues,
      backgroundColor: parsed.frame?.backgroundColor ?? defaultDesignerValues.backgroundColor,
      frameColor: parsed.frame?.photoMatColor ?? defaultDesignerValues.frameColor,
      textColor: parsed.caption?.textColor ?? defaultDesignerValues.textColor,
      accentColor: parsed.frame?.accentColor ?? defaultDesignerValues.accentColor,
      sidePadding: parsed.frame?.sidePaddingPercent ?? defaultDesignerValues.sidePadding,
      bottomPadding: parsed.frame?.bottomPaddingPercent ?? defaultDesignerValues.bottomPadding,
      imageRadius: parsed.image?.radiusPx ?? defaultDesignerValues.imageRadius,
      textScale: parsed.caption?.textScale ?? defaultDesignerValues.textScale,
      iconScale: parsed.caption?.iconScale ?? defaultDesignerValues.iconScale,
      showExif: parsed.caption?.showExif ?? defaultDesignerValues.showExif,
      showBrand: parsed.caption?.showBrand ?? defaultDesignerValues.showBrand,
      titleText: parsed.caption?.titleText ?? defaultDesignerValues.titleText,
      subtitleText: parsed.caption?.subtitleText ?? defaultDesignerValues.subtitleText,
      showWatermark: Boolean(parsed.layers?.find?.((layer: { type: string }) => layer.type === 'TEXT_WATERMARK')) ?? defaultDesignerValues.showWatermark,
      watermarkText: parsed.layers?.find?.((layer: { type: string }) => layer.type === 'TEXT_WATERMARK')?.text ?? defaultDesignerValues.watermarkText,
      watermarkOpacity: Math.round((parsed.layers?.find?.((layer: { type: string }) => layer.type === 'TEXT_WATERMARK')?.opacity ?? 0.18) * 100),
      showDecorativeLine: Boolean(parsed.layers?.find?.((layer: { type: string }) => layer.type === 'DECORATIVE_LINE')) ?? defaultDesignerValues.showDecorativeLine,
      decorativeLineWidth: parsed.layers?.find?.((layer: { type: string }) => layer.type === 'DECORATIVE_LINE')?.strokeWidthPx ?? defaultDesignerValues.decorativeLineWidth,
      showLogo: Boolean(parsed.layers?.find?.((layer: { type: string }) => layer.type === 'LOGO_PLACEHOLDER')) ?? defaultDesignerValues.showLogo,
      logoText: parsed.layers?.find?.((layer: { type: string }) => layer.type === 'LOGO_PLACEHOLDER')?.text ?? defaultDesignerValues.logoText,
      logoX: parsed.layers?.find?.((layer: { type: string }) => layer.type === 'LOGO_PLACEHOLDER')?.xPercent ?? defaultDesignerValues.logoX,
      logoY: parsed.layers?.find?.((layer: { type: string }) => layer.type === 'LOGO_PLACEHOLDER')?.yPercent ?? defaultDesignerValues.logoY,
      defaultFormat: parsed.defaultFormat ?? parsed.export?.defaultFormat ?? defaultDesignerValues.defaultFormat,
      jpegQuality: parsed.export?.jpegQuality?.default ?? defaultDesignerValues.jpegQuality,
    };
  } catch {
    return defaultDesignerValues;
  }
}

function buildTemplateJson(values: DesignerValues) {
  return {
    schemaVersion: 1,
    renderer: 'android-native-compose-canvas-v1',
    formats: ['JPEG', 'PNG'],
    defaultFormat: values.defaultFormat,
    frame: {
      backgroundColor: values.backgroundColor,
      photoMatColor: values.frameColor,
      accentColor: values.accentColor,
      sidePaddingPercent: values.sidePadding,
      bottomPaddingPercent: values.bottomPadding,
    },
    image: {
      radiusPx: values.imageRadius,
      preserveOriginalPixels: true,
      decodeStrategy: 'bounds-first-sampled-preview-fullres-export',
    },
    caption: {
      textColor: values.textColor,
      textScale: values.textScale,
      iconScale: values.iconScale,
      showExif: values.showExif,
      showBrand: values.showBrand,
      titleText: values.titleText,
      subtitleText: values.subtitleText,
    },
    layers: [
      ...(values.showWatermark
        ? [
            {
              type: 'TEXT_WATERMARK',
              text: values.watermarkText || 'RJLP',
              color: '#ffffff',
              opacity: values.watermarkOpacity / 100,
              anchor: 'PHOTO_BOTTOM_END',
              marginPercent: 3,
            },
          ]
        : []),
      ...(values.showDecorativeLine
        ? [
            {
              type: 'DECORATIVE_LINE',
              color: values.accentColor,
              opacity: 0.55,
              anchor: 'CAPTION_TOP_START',
              widthPercent: 38,
              strokeWidthPx: values.decorativeLineWidth,
            },
          ]
        : []),
      ...(values.showLogo
        ? [
            {
              type: 'LOGO_PLACEHOLDER',
              text: values.logoText || 'LOGO',
              xPercent: values.logoX,
              yPercent: values.logoY,
              opacity: 0.85,
            },
          ]
        : []),
    ],
    export: {
      defaultFormat: values.defaultFormat,
      jpegQuality: { default: values.jpegQuality, min: 70, max: 100 },
      png: { lossless: true },
      maxBatchSize: 10,
      progressRequired: true,
    },
  };
}
