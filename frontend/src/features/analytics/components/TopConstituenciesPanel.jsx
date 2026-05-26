import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import Card, { CardHeader, CardBody } from '../../../components/ui/Card.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';

export default function TopConstituenciesPanel({ items }) {
  const { t } = useTranslation();
  const rows = Array.isArray(items) ? items.slice(0, 10) : [];

  return (
    <Card>
      <CardHeader>
        <h2 className="text-base font-semibold text-gray-900">{t('dashboard.topConstituencies')}</h2>
      </CardHeader>
      <CardBody>
        {rows.length === 0 ? (
          <EmptyState title={t('common.empty')} />
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full text-sm">
              <thead>
                <tr className="text-left text-xs uppercase tracking-wide text-gray-500">
                  <th className="px-2 py-2">{t('dashboard.rank')}</th>
                  <th className="px-2 py-2">{t('constituency.title')}</th>
                  <th className="px-2 py-2 text-right">{t('dashboard.posts')}</th>
                  <th className="px-2 py-2 text-right">{t('dashboard.resolved')}</th>
                  <th className="px-2 py-2 text-right">{t('dashboard.percentResolved')}</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {rows.map((c, idx) => {
                  const total = Number(c.totalPosts) || 0;
                  const resolved = Number(c.resolvedCount) || 0;
                  const pct = total > 0 ? (resolved / total) * 100 : 0;
                  return (
                    <tr key={c.id} className="hover:bg-gray-50">
                      <td className="px-2 py-2 font-medium text-gray-700">{idx + 1}</td>
                      <td className="px-2 py-2">
                        <Link
                          to={`/constituencies/${c.id}`}
                          className="text-primary-700 hover:underline"
                        >
                          {c.number ? `${c.number} — ` : ''}
                          {c.name}
                        </Link>
                      </td>
                      <td className="px-2 py-2 text-right tabular-nums">{total}</td>
                      <td className="px-2 py-2 text-right tabular-nums">{resolved}</td>
                      <td className="px-2 py-2 text-right tabular-nums">
                        {total > 0 ? `${pct.toFixed(1)}%` : '—'}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </CardBody>
    </Card>
  );
}
