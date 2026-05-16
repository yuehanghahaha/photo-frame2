import { Button, Card, Form, Input, InputNumber, Modal, Select, Space, Tabs, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, apiPost, type PageResult } from '../api/client';
import type { LearningArticle, LearningCategory } from '../api/types';
import PageHeader from '../components/PageHeader';

export default function LearningPage() {
  const [categories, setCategories] = useState<LearningCategory[]>([]);
  const [articles, setArticles] = useState<LearningArticle[]>([]);
  const [submissions, setSubmissions] = useState<LearningArticle[]>([]);
  const [articleOpen, setArticleOpen] = useState(false);
  const [categoryOpen, setCategoryOpen] = useState(false);
  const [articleForm] = Form.useForm();
  const [categoryForm] = Form.useForm();

  async function loadAll() {
    const [categoryList, articlePage, submissionPage] = await Promise.all([
      apiGet<LearningCategory[]>('/v1/learning/categories'),
      apiGet<PageResult<LearningArticle>>('/admin/v1/learning/articles', { page: 1, size: 50 }),
      apiGet<PageResult<LearningArticle>>('/admin/v1/learning/articles', { reviewStatus: 'PENDING', page: 1, size: 50 }),
    ]);
    setCategories(categoryList);
    setArticles(articlePage.records ?? []);
    setSubmissions(submissionPage.records ?? []);
  }

  async function createArticle() {
    const values = await articleForm.validateFields();
    await apiPost<LearningArticle>('/admin/v1/learning/articles', {
      ...values,
      authorType: 'ADMIN',
      contentFormat: 'MARKDOWN',
      status: 'PUBLISHED',
      reviewStatus: 'APPROVED',
      tagsJson: JSON.stringify(values.tags ? String(values.tags).split(',').map((item) => item.trim()).filter(Boolean) : []),
    });
    message.success('互学文章已发布');
    setArticleOpen(false);
    articleForm.resetFields();
    await loadAll();
  }

  async function createCategory() {
    const values = await categoryForm.validateFields();
    await apiPost<LearningCategory>('/admin/v1/learning/categories', values);
    message.success('互学分类已创建');
    setCategoryOpen(false);
    categoryForm.resetFields();
    await loadAll();
  }

  async function approveArticle(id: number) {
    await apiPost<LearningArticle>(`/admin/v1/learning/articles/${id}/review`, {
      reviewStatus: 'APPROVED',
      status: 'PUBLISHED',
      reviewNote: '后台审核通过',
    });
    message.success('投稿已通过');
    await loadAll();
  }

  useEffect(() => {
    loadAll();
  }, []);

  return (
    <>
      <PageHeader title="互学管理" description="管理摄影学习资料、分类、精英用户投稿审核和榜单数据。" />
      <Card
        extra={
          <Space>
            <Button onClick={() => setCategoryOpen(true)}>新建分类</Button>
            <Button type="primary" onClick={() => setArticleOpen(true)}>发布文章</Button>
          </Space>
        }
      >
        <Tabs
          items={[
            { key: 'articles', label: '文章', children: <LearningTable articles={articles} categories={categories} /> },
            { key: 'submissions', label: '投稿审核', children: <LearningTable articles={submissions} categories={categories} onApprove={approveArticle} /> },
            { key: 'categories', label: '分类', children: <CategoryTable categories={categories} /> },
          ]}
        />
      </Card>
      <Modal title="发布互学文章" open={articleOpen} onOk={createArticle} onCancel={() => setArticleOpen(false)} width={760}>
        <Form layout="vertical" form={articleForm}>
          <Form.Item label="标题" name="title" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item label="分类" name="categoryId" rules={[{ required: true }]}>
            <Select options={categories.map((item) => ({ label: item.name, value: item.id }))} />
          </Form.Item>
          <Form.Item label="摘要" name="summary">
            <Input.TextArea rows={2} />
          </Form.Item>
          <Form.Item label="标签，英文逗号分隔" name="tags">
            <Input placeholder="构图,留白,街拍" />
          </Form.Item>
          <Form.Item label="预计阅读分钟" name="estimatedMinutes">
            <InputNumber min={1} max={120} />
          </Form.Item>
          <Form.Item label="正文 Markdown" name="content" rules={[{ required: true }]}>
            <Input.TextArea rows={8} />
          </Form.Item>
        </Form>
      </Modal>
      <Modal title="新建互学分类" open={categoryOpen} onOk={createCategory} onCancel={() => setCategoryOpen(false)}>
        <Form layout="vertical" form={categoryForm} initialValues={{ status: 'ENABLED', sortOrder: 0 }}>
          <Form.Item label="分类编码" name="code" rules={[{ required: true }]}>
            <Input placeholder="street" />
          </Form.Item>
          <Form.Item label="分类名称" name="name" rules={[{ required: true }]}>
            <Input placeholder="街拍" />
          </Form.Item>
          <Form.Item label="排序" name="sortOrder">
            <InputNumber min={0} />
          </Form.Item>
          <Form.Item label="状态" name="status">
            <Select options={[{ label: '启用', value: 'ENABLED' }, { label: '停用', value: 'DISABLED' }]} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}

function LearningTable({
  articles,
  categories,
  onApprove,
}: {
  articles: LearningArticle[];
  categories: LearningCategory[];
  onApprove?: (id: number) => Promise<void>;
}) {
  return (
    <Table<LearningArticle>
      rowKey="id"
      columns={[
        { title: '标题', dataIndex: 'title' },
        { title: '分类', dataIndex: 'categoryId', render: (value: number) => categories.find((item) => item.id === value)?.name ?? value },
        { title: '状态', dataIndex: 'status', render: (value) => <Tag>{value}</Tag> },
        { title: '审核', dataIndex: 'reviewStatus', render: (value) => <Tag>{value}</Tag> },
        { title: '浏览', dataIndex: 'viewCount' },
        { title: '点赞', dataIndex: 'likeCount' },
        { title: '收藏', dataIndex: 'favoriteCount' },
        {
          title: '操作',
          render: (_, record) => onApprove ? <Button size="small" onClick={() => onApprove(record.id)}>通过</Button> : null,
        },
      ]}
      dataSource={articles}
    />
  );
}

function CategoryTable({ categories }: { categories: LearningCategory[] }) {
  return (
    <Table<LearningCategory>
      rowKey="id"
      columns={[
        { title: '编码', dataIndex: 'code' },
        { title: '名称', dataIndex: 'name' },
        { title: '状态', dataIndex: 'status', render: (value) => <Tag>{value}</Tag> },
      ]}
      dataSource={categories}
    />
  );
}
