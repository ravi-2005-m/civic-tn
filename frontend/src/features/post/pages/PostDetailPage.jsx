import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Card from '../../../components/ui/Card.jsx';
import Badge from '../../../components/ui/Badge.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import CategoryBadge from '../components/CategoryBadge.jsx';
import UpvoteButton from '../../engagement/components/UpvoteButton.jsx';
import BookmarkButton from '../../engagement/components/BookmarkButton.jsx';
import CommentSection from '../../engagement/components/CommentSection.jsx';
import FlagPostMenu from '../../engagement/components/FlagPostMenu.jsx';
import ShareButton from '../components/ShareButton.jsx';
import { POST_TYPES } from '../../../lib/constants.js';
import { useAuth } from '../../../context/AuthContext.jsx';

function formatDate(value) {
  if (!value) return '';
  try {
    return new Date(value).toLocaleString();
  } catch {
    return '';
  }
}

export default function PostDetailPage() {
  const { id } = useParams();
  const { t } = useTranslation();
  const { isAuthenticated, user: currentUser } = useAuth();
  const { data: post, loading, error } = useApi(`/posts/${id}`);
  const [upvoteError, setUpvoteError] = useState(null);

  if (loading) {
    return (
      <div className="flex min-h-[40vh] items-center justify-center">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="mx-auto max-w-3xl p-6">
        <Alert variant="error">{error}</Alert>
      </div>
    );
  }

  if (!post) return null;

  const typeMeta = POST_TYPES.find((tp) => tp.value === post.type);
  const author = post.anonymous ? t('post.anonymousAuthor') : post.authorName || post.author?.name;
  const canEdit =
    !!currentUser &&
    ((post.authorId != null && currentUser.id === post.authorId) || currentUser.role === 'ADMIN');

  return (
    <div className="mx-auto max-w-3xl px-4 py-6 sm:px-6">
      <Card className="p-5">
        <div className="flex flex-wrap items-center gap-2 text-xs">
          {post.type && <Badge color={typeMeta?.color}>{t(`type.${post.type}`)}</Badge>}
          <CategoryBadge category={post.category} />
          <StatusBadge status={post.status} />
          {post.anonymous && (
            <Badge color="bg-slate-200 text-slate-700">{t('post.anonymousBadge')}</Badge>
          )}
          <span className="ml-auto text-gray-400">{formatDate(post.createdAt)}</span>
        </div>
        <div className="mt-3 flex flex-wrap items-start justify-between gap-3">
          <h1 className="text-2xl font-bold text-gray-900">{post.title}</h1>
          {canEdit && (
            <Link
              to={`/posts/${post.id}/edit`}
              className="inline-flex shrink-0 items-center rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              {t('post.edit')}
            </Link>
          )}
        </div>
        <p className="mt-1 text-xs text-gray-500">
          {t('post.by')} {author || t('post.anonymousAuthor')}
        </p>

        {post.body && (
          <p className="mt-4 whitespace-pre-line text-sm text-gray-800">{post.body}</p>
        )}

        {Array.isArray(post.images) && post.images.length > 0 && (
          <div className="mt-4 grid grid-cols-2 gap-2 sm:grid-cols-3">
            {post.images.map((img) => {
              const src = img.url || img;
              return (
                <a key={img.id || src} href={src} target="_blank" rel="noreferrer">
                  <img src={src} alt="" className="h-32 w-full rounded-md object-cover" />
                </a>
              );
            })}
          </div>
        )}

        {upvoteError && (
          <div className="mt-3">
            <Alert variant="error">{upvoteError}</Alert>
          </div>
        )}

        <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex flex-wrap items-center gap-3">
            <UpvoteButton
              postId={post.id}
              initialCount={post.upvoteCount ?? 0}
              initialUpvoted={!!post.upvoted}
              onError={setUpvoteError}
            />
            <BookmarkButton postId={post.id} onError={setUpvoteError} />
            <ShareButton postId={post.id} title={post.title} />
          </div>
          {isAuthenticated && <FlagPostMenu postId={post.id} />}
        </div>
      </Card>

      <CommentSection postId={post.id} />
    </div>
  );
}
