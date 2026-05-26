import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ArrowUp, MessageSquare } from 'lucide-react';
import Card, { CardHeader, CardBody } from '../../../components/ui/Card.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';

export default function TopPostsPanel({ posts }) {
  const { t } = useTranslation();
  const items = Array.isArray(posts) ? posts : [];

  return (
    <Card>
      <CardHeader>
        <h2 className="text-base font-semibold text-gray-900">{t('dashboard.topPosts')}</h2>
      </CardHeader>
      <CardBody>
        {items.length === 0 ? (
          <EmptyState title={t('common.empty')} />
        ) : (
          <ul className="divide-y divide-gray-100">
            {items.map((p) => (
              <li key={p.id} className="flex flex-wrap items-center gap-2 py-2 text-sm">
                <span className="inline-flex items-center gap-1 text-gray-600">
                  <ArrowUp className="h-3.5 w-3.5" />
                  <span className="tabular-nums">{p.upvoteCount ?? 0}</span>
                </span>
                <span className="inline-flex items-center gap-1 text-gray-600">
                  <MessageSquare className="h-3.5 w-3.5" />
                  <span className="tabular-nums">{p.commentCount ?? 0}</span>
                </span>
                <span className="text-gray-300">|</span>
                <Link
                  to={`/posts/${p.id}`}
                  className="flex-1 truncate font-medium text-primary-700 hover:underline"
                >
                  {p.title}
                </Link>
                <small className="text-xs text-gray-500">
                  {p.category ? t(`category.${p.category}`) : ''}
                  {p.category && p.status ? ', ' : ''}
                  {p.status ? t(`status.${p.status}`) : ''}
                </small>
              </li>
            ))}
          </ul>
        )}
      </CardBody>
    </Card>
  );
}
