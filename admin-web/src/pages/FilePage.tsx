import { Button, Card, Space, Table, Tag } from 'antd';
import { useEffect, useState } from 'react';
import { apiGet, type PageResult } from '../api/client';
import type { OssFile } from '../api/types';
import PageHeader from '../components/PageHeader';

function uploadMode(file: OssFile) {
  try {
    const parsed = JSON.parse(file.extensionJson ?? '{}') as { uploadMode?: string };
    return parsed.uploadMode ?? '-';
  } catch {
    return '-';
  }
}

export default function FilePage() {
  const [files, setFiles] = useState<OssFile[]>([]);
  const [loading, setLoading] = useState(false);

  async function loadFiles() {
    setLoading(true);
    try {
      const page = await apiGet<PageResult<OssFile>>('/admin/v1/files', { page: 1, size: 50 });
      setFiles(page.records ?? []);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadFiles();
  }, []);

  return (
    <>
      <PageHeader title="文件台账" description="查看 OSS 对象、业务归属、直传模式、审核状态和上传状态。" />
      <Card extra={<Button onClick={loadFiles}>刷新</Button>}>
        <Table<OssFile>
          loading={loading}
          rowKey="id"
          columns={[
            { title: '业务', dataIndex: 'bizType', width: 150 },
            { title: 'Bucket', dataIndex: 'bucketName', width: 180 },
            { title: '对象 Key', dataIndex: 'objectKey', ellipsis: true },
            { title: '类型', dataIndex: 'contentType', width: 130 },
            { title: '大小', dataIndex: 'fileSize', width: 110, render: (value: number) => `${(value / 1024 / 1024).toFixed(2)} MB` },
            { title: '上传模式', width: 150, render: (_, file) => <Tag color={uploadMode(file) === 'OSS_POST_POLICY' ? 'green' : 'default'}>{uploadMode(file)}</Tag> },
            { title: '上传', dataIndex: 'status', width: 130, render: (value) => <Tag>{value}</Tag> },
            { title: '审核', dataIndex: 'scanStatus', width: 130, render: (value) => <Tag>{value}</Tag> },
            {
              title: '链接',
              width: 90,
              render: (_, file) => file.publicUrl ? (
                <Space>
                  <a href={file.publicUrl} target="_blank" rel="noreferrer">打开</a>
                </Space>
              ) : '-',
            },
            { title: '创建时间', dataIndex: 'createdAt', width: 190 },
          ]}
          dataSource={files}
        />
      </Card>
    </>
  );
}
