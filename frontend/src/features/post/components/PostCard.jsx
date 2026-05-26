import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { MessageCircle, ThumbsUp } from 'lucide-react';
import Card from '../../../components/ui/Card.jsx';
import Badge from '../../../components/ui/Badge.jsx';
import StatusBadge from './StatusBadge.jsx';
import CategoryBadge from './CategoryBadge.jsx';
import { POST_TYPES } from '../../../lib/constants.js';

function formatDate(value) {
  if (!value) return '';
  try {
    return new Date(value).toLocaleDateString();
  } catch {
    return '';
  }
}

export default function PostCard({ post }) {
  const { t } = useTranslation();
  if (!post) return null;
  const typeMeta = POST_TYPES.find((tp) => tp.value === post.type);
  const author = post.anonymous ? t('post.anonymousAuthor') : post.authorName || post.author?.name;

  return (
    <Card className="p-4">
      <div className="flex flex-wrap items-center gap-2 text-xs">
        {post.type && <Badge color={typeMeta?.color}>{t(`type.${post.type}`)}</Badge>}
        <CategoryBadge category={post.category} />
        <StatusBadge status={post.status} />
        <span className="ml-auto text-gray-400">{formatDate(post.createdAt)}</span>
      </div>
      <Link to={`/posts/${post.id}`} className="mt-2 block">
        <h3 className="text-base font-semibold text-gray-900 hover:text-primary-700">{post.title}</h3>
      </Link>
      {post.body && (
        <p className="mt-1 line-clamp-2 text-sm text-gray-600">{post.body}</p>
      )}
      <div className="mt-3 flex items-center justify-between text-xs text-gray-500">
        <span>
          {t('post.by')} {author || t('post.anonymousAuthor')}
        </span>
        <div className="flex items-center gap-3">
          <span className="inline-flex items-center gap-1">
            <ThumbsUp className="h-3.5 w-3.5" />
            {post.upvoteCount ?? 0}
          </span>
          <span className="inline-flex items-center gap-1">
            <MessageCircle className="h-3.5 w-3.5" />
            {post.commentCount ?? 0}
          </span>
        </div>
      </div>
    </Card>
  );
}
