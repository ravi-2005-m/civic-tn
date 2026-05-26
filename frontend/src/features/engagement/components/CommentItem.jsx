import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Trash2 } from 'lucide-react';
import { useAuth } from '../../../context/AuthContext.jsx';
import api, { extractErrorMessage } from '../../../lib/axios.js';

function formatDate(value) {
  if (!value) return '';
  try {
    return new Date(value).toLocaleString();
  } catch {
    return '';
  }
}

export default function CommentItem({ comment, onDeleted }) {
  const { t } = useTranslation();
  const { user } = useAuth();
  const [deleting, setDeleting] = useState(false);
  const [error, setError] = useState(null);

  const canDelete =
    user && (user.id === comment.authorId || user.role === 'MODERATOR' || user.role === 'ADMIN');

  const onDelete = async () => {
    setError(null);
    setDeleting(true);
    try {
      await api.delete(`/posts/comments/${comment.id}`);
      onDeleted?.(comment.id);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="border-b border-gray-100 py-3 last:border-b-0">
      <div className="flex items-center justify-between text-xs text-gray-500">
        <span className="font-medium text-gray-700">{comment.authorName || t('post.anonymousAuthor')}</span>
        <span>{formatDate(comment.createdAt)}</span>
      </div>
      <p className="mt-1 whitespace-pre-line text-sm text-gray-800">{comment.body}</p>
      {canDelete && (
        <div className="mt-2">
          <button
            type="button"
            onClick={onDelete}
            disabled={deleting}
            className="inline-flex items-center gap-1 text-xs text-red-600 hover:text-red-700 disabled:opacity-50"
          >
            <Trash2 className="h-3 w-3" />
            {t('common.close')}
          </button>
        </div>
      )}
      {error && <p className="mt-1 text-xs text-red-600">{error}</p>}
    </div>
  );
}
