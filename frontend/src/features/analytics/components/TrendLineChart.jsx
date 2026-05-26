import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { useTranslation } from 'react-i18next';
import EmptyState from '../../../components/common/EmptyState.jsx';

export default function TrendLineChart({ data }) {
  const { t } = useTranslation();
  const series = Array.isArray(data) ? data : [];
  const chartData = series.map((d) => ({
    date: d.date || d.day || d.label,
    value: d.count ?? d.value ?? 0,
  }));

  if (chartData.length === 0) return <EmptyState title={t('common.empty')} />;

  return (
    <div className="h-64 w-full">
      <ResponsiveContainer>
        <LineChart data={chartData}>
          <CartesianGrid strokeDasharray="3 3" stroke="#f3f4f6" />
          <XAxis dataKey="date" tick={{ fontSize: 11 }} />
          <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
          <Tooltip />
          <Line type="monotone" dataKey="value" stroke="#dc2626" strokeWidth={2} dot={false} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
