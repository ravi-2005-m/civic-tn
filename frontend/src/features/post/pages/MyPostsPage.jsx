import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import PostCard from '../components/PostCard.jsx';

export default function MyPostsPage() {
  const { t } = useTranslation();
  const { data, loading, error } = useApi('/users/me/posts');
  const posts = Array.isArray(data) ? data : data?.content || [];

  return (
    <div className="mx-auto max-w-3xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('profile.myPosts')}</h1>

      {loading && (
        <div className="flex justify-center py-12">
          <Spinner size="lg" />
        </div>
      )}
      {error && <Alert variant="error">{error}</Alert>}
      {!loading && !error && posts.length === 0 && <EmptyState title={t('post.noPosts')} />}

      <div className="space-y-3">
        {posts.map((p) => (
          <PostCard key={p.id} post={p} />
        ))}
      </div>
    </div>
  );
}
