import { useState } from 'react';
import { ThumbsUp } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import { useAuth } from '../../../context/AuthContext.jsx';

export default function UpvoteButton({ postId, initialCount = 0, initialUpvoted = false, onError }) {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();
  const [count, setCount] = useState(initialCount);
  const [upvoted, setUpvoted] = useState(initialUpvoted);
  const [busy, setBusy] = useState(false);

  const handleClick = async () => {
    if (!isAuthenticated || busy) return;
    // Optimistic update
    const prevCount = count;
    const prevUpvoted = upvoted;
    setUpvoted(!prevUpvoted);
    setCount(prevUpvoted ? prevCount - 1 : prevCount + 1);
    setBusy(true);
    try {
      await api.post(`/posts/${postId}/upvote`);
    } catch (err) {
      // Roll back
      setUpvoted(prevUpvoted);
      setCount(prevCount);
      onError?.(extractErrorMessage(err, t('common.error')));
    } finally {
      setBusy(false);
    }
  };

  return (
    <button
      type="button"
      onClick={handleClick}
      disabled={!isAuthenticated || busy}
      className={`inline-flex items-center gap-2 rounded-md border px-3 py-1.5 text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-50 ${
        upvoted
          ? 'border-primary-300 bg-primary-50 text-primary-700'
          : 'border-gray-300 bg-white text-gray-700 hover:bg-gray-50'
      }`}
      aria-pressed={upvoted}
    >
      <ThumbsUp className="h-4 w-4" />
      <span>{upvoted ? t('post.upvoted') : t('post.upvote')}</span>
      <span className="text-xs text-gray-500">({count})</span>
    </button>
  );
}
