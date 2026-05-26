import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { useTranslation } from 'react-i18next';
import { POST_CATEGORIES } from '../../../lib/constants.js';
import EmptyState from '../../../components/common/EmptyState.jsx';

export default function CategoryChart({ data }) {
  const { t } = useTranslation();
  const entries = data && typeof data === 'object' ? data : {};
  const chartData = POST_CATEGORIES.map((c) => ({
    name: t(`category.${c.value}`),
    value: entries[c.value] ?? 0,
  }));
  const hasData = chartData.some((d) => d.value > 0);

  if (!hasData) return <EmptyState title={t('common.empty')} />;

  return (
    <div className="h-64 w-full">
      <ResponsiveContainer>
        <BarChart data={chartData}>
          <CartesianGrid strokeDasharray="3 3" stroke="#f3f4f6" />
          <XAxis dataKey="name" tick={{ fontSize: 11 }} interval={0} angle={-20} textAnchor="end" height={50} />
          <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
          <Tooltip />
          <Bar dataKey="value" fill="#dc2626" radius={[4, 4, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
