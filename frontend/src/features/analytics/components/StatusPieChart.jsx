import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from 'recharts';
import { useTranslation } from 'react-i18next';
import { POST_STATUSES } from '../../../lib/constants.js';
import EmptyState from '../../../components/common/EmptyState.jsx';

const HEX = {
  OPEN: '#3b82f6',
  ACKNOWLEDGED: '#f59e0b',
  RESOLVED: '#10b981',
  CLOSED: '#6b7280',
};

export default function StatusPieChart({ data }) {
  const { t } = useTranslation();
  const entries = data && typeof data === 'object' ? data : {};
  const chartData = POST_STATUSES.map((s) => ({
    name: t(`status.${s.value}`),
    key: s.value,
    value: entries[s.value] ?? 0,
  })).filter((d) => d.value > 0);

  if (chartData.length === 0) return <EmptyState title={t('common.empty')} />;

  return (
    <div className="h-64 w-full">
      <ResponsiveContainer>
        <PieChart>
          <Pie
            data={chartData}
            dataKey="value"
            nameKey="name"
            outerRadius={80}
            innerRadius={40}
            label={(entry) => entry.name}
          >
            {chartData.map((entry) => (
              <Cell key={entry.key} fill={HEX[entry.key] || '#9ca3af'} />
            ))}
          </Pie>
          <Tooltip />
          <Legend />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
