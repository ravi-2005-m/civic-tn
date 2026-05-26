import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import Card, { CardHeader, CardBody } from '../../../components/ui/Card.jsx';
import Select from '../../../components/ui/Select.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import SkeletonCard from '../../../components/ui/SkeletonCard.jsx';
import CategoryChart from '../components/CategoryChart.jsx';
import StatusPieChart from '../components/StatusPieChart.jsx';
import TrendLineChart from '../components/TrendLineChart.jsx';
import TopPostsPanel from '../components/TopPostsPanel.jsx';
import TopConstituenciesPanel from '../components/TopConstituenciesPanel.jsx';
import { useLanguage } from '../../../context/LanguageContext.jsx';

function StatCard({ label, value, accentClass = 'bg-primary-500' }) {
  return (
    <Card className="overflow-hidden">
      <div className={`h-1 w-full ${accentClass}`} />
      <div className="px-4 py-3">
        <p className="text-xs font-medium uppercase tracking-wide text-gray-500">{label}</p>
        <p className="mt-1 text-3xl font-bold text-gray-900">{value}</p>
      </div>
    </Card>
  );
}

function formatRate(value) {
  const n = Number(value);
  if (!Number.isFinite(n) || n === 0) return '—';
  return `${n.toFixed(1)}%`;
}

export default function DashboardPage() {
  const { t } = useTranslation();
  const { language } = useLanguage();
  const [scope, setScope] = useState('STATE');

  const { data: constituenciesData } = useApi('/constituencies');
  const constituencies = Array.isArray(constituenciesData)
    ? constituenciesData
    : constituenciesData?.content || [];

  const isState = scope === 'STATE';
  const analyticsUrl = isState
    ? '/analytics/state'
    : scope
      ? `/analytics/constituency/${scope}`
      : null;
  const { data, loading, error } = useApi(analyticsUrl, { deps: [scope] });

  // Backend returns different field names for state vs constituency stats:
  //   /analytics/state → byCategoryStatewide, byStatusStatewide, topConstituencies
  //   /analytics/constituency/{id} → byCategory, byType, topPosts
  const byCategory = data?.byCategoryStatewide || data?.byCategory || data?.categories;
  const byStatus = data?.byStatusStatewide || data?.byStatus || data?.statuses;
  const trend = data?.trend || data?.timeline || data?.byDay;

  const stateStats = isState
    ? [
        { label: t('dashboard.totalConstituencies'), value: data?.totalConstituencies ?? 0, accentClass: 'bg-primary-500' },
        { label: t('dashboard.totalPosts'), value: data?.totalPosts ?? 0, accentClass: 'bg-indigo-500' },
        { label: t('dashboard.resolved'), value: data?.totalResolved ?? 0, accentClass: 'bg-emerald-500' },
        { label: t('dashboard.resolutionRate'), value: formatRate(data?.resolutionRatePct), accentClass: 'bg-amber-500' },
      ]
    : null;

  const constituencyStats = !isState
    ? [
        { label: t('dashboard.totalPosts'), value: data?.totalPosts ?? 0, accentClass: 'bg-primary-500' },
        { label: t('dashboard.open'), value: data?.openCount ?? 0, accentClass: 'bg-amber-500' },
        { label: t('dashboard.acknowledged'), value: data?.acknowledgedCount ?? 0, accentClass: 'bg-indigo-500' },
        { label: t('dashboard.resolved'), value: data?.resolvedCount ?? 0, accentClass: 'bg-emerald-500' },
      ]
    : null;

  const statsToRender = stateStats || constituencyStats || [];

  return (
    <div className="mx-auto max-w-6xl px-4 py-6 sm:px-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <h1 className="text-2xl font-bold text-gray-900">{t('dashboard.title')}</h1>
        <div className="w-full sm:w-72">
          <Select
            label={t('dashboard.selectScope')}
            value={scope}
            onChange={(e) => setScope(e.target.value)}
          >
            <option value="STATE">{t('dashboard.allTn')}</option>
            {constituencies.map((c) => {
              const name = language === 'ta' && c.nameTa ? c.nameTa : c.name || c.nameEn;
              return (
                <option key={c.id} value={c.id}>
                  {c.number ? `${c.number} — ` : ''}{name}
                </option>
              );
            })}
          </Select>
        </div>
      </div>

      {loading && (
        <div className="mt-6 grid gap-4 grid-cols-2 md:grid-cols-4">
          <SkeletonCard className="h-32" />
          <SkeletonCard className="h-32" />
          <SkeletonCard className="h-32" />
          <SkeletonCard className="h-32" />
        </div>
      )}
      {error && (
        <div className="mt-4">
          <Alert variant="error">{error}</Alert>
        </div>
      )}

      {!loading && !error && (
        <>
          <div className="mt-6 grid gap-4 grid-cols-2 md:grid-cols-4">
            {statsToRender.map((s) => (
              <StatCard key={s.label} label={s.label} value={s.value} accentClass={s.accentClass} />
            ))}
          </div>

          <div className="mt-6 grid gap-4 md:grid-cols-2">
            <Card>
              <CardHeader>
                <h2 className="text-base font-semibold text-gray-900">{t('dashboard.categoryBreakdown')}</h2>
              </CardHeader>
              <CardBody>
                <CategoryChart data={byCategory} />
              </CardBody>
            </Card>
            <Card>
              <CardHeader>
                <h2 className="text-base font-semibold text-gray-900">{t('dashboard.statusBreakdown')}</h2>
              </CardHeader>
              <CardBody>
                <StatusPieChart data={byStatus} />
              </CardBody>
            </Card>
            <Card className="md:col-span-2">
              <CardHeader>
                <h2 className="text-base font-semibold text-gray-900">{t('dashboard.trend')}</h2>
              </CardHeader>
              <CardBody>
                <TrendLineChart data={trend} />
              </CardBody>
            </Card>
            <div className="md:col-span-2">
              {isState ? (
                <TopConstituenciesPanel items={data?.topConstituencies} />
              ) : (
                <TopPostsPanel posts={data?.topPosts} />
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
