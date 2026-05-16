import { Card, Statistic } from 'antd';
import type { ReactNode } from 'react';

type MetricCardProps = {
  title: string;
  value: number | string;
  icon: ReactNode;
};

export default function MetricCard({ title, value, icon }: MetricCardProps) {
  return (
    <Card className="metric-card">
      <Statistic title={title} value={value} prefix={icon} />
    </Card>
  );
}
