import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Button from '../../../components/ui/Button.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import PostCard from '../../post/components/PostCard.jsx';

export default function BookmarksPage() {
  const { t } = useTranslation();
  const [page, setPage] = useState(0);
  const { data, loading, error } = useApi('/users/me/bookmarks', {
    params: { page, size: 20 },
    deps: [page],
  });

  const posts = Array.isArray(data) ? data : data?.content || [];
  const totalPages = data?.totalPages ?? 1;

  return (
    <div className="mx-auto max-w-3xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('profile.bookmarks')}</h1>

      {loading && (
        <div className="flex justify-center py-12">
          <Spinner size="lg" />
        </div>
      )}
      {error && <Alert variant="error">{error}</Alert>}
      {!loading && !error && posts.length === 0 && (
        <EmptyState title={t('profile.noBookmarks')} />
      )}

      <div className="space-y-3">
        {posts.map((p) => (
          <PostCard key={p.id} post={p} />
        ))}
      </div>

      {totalPages > 1 && (
        <div className="mt-4 flex items-center justify-center gap-3">
          <Button
            type="button"
            variant="secondary"
            size="sm"
            disabled={page === 0}
            onClick={() => setPage((p) => Math.max(0, p - 1))}
          >
            {t('common.previous')}
          </Button>
          <span className="text-sm text-gray-600">
            {t('common.page')} {page + 1} {t('common.of')} {totalPages}
          </span>
          <Button
            type="button"
            variant="secondary"
            size="sm"
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((p) => p + 1)}
          >
            {t('common.next')}
          </Button>
        </div>
      )}
    </div>
  );
}
