import { useEffect, useState } from 'react';
import { Bookmark } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import { useAuth } from '../../../context/AuthContext.jsx';

export default function BookmarkButton({ postId, onError }) {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();
  const [bookmarked, setBookmarked] = useState(false);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!isAuthenticated || !postId) return undefined;
    let cancelled = false;
    (async () => {
      try {
        const res = await api.get(`/posts/${postId}/bookmark/status`);
        const payload = res.data?.data ?? res.data;
        if (!cancelled) setBookmarked(!!payload?.bookmarked);
      } catch {
        // Silent — initial status is non-critical and defaults to false.
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [postId, isAuthenticated]);

  const handleClick = async () => {
    if (!isAuthenticated || busy) return;
    const prev = bookmarked;
    setBookmarked(!prev);
    setBusy(true);
    try {
      const res = await api.post(`/posts/${postId}/bookmark`);
      const payload = res.data?.data ?? res.data;
      // Server is source of truth — sync with response in case of mismatch.
      if (typeof payload?.bookmarked === 'boolean') {
        setBookmarked(payload.bookmarked);
      }
    } catch (err) {
      setBookmarked(prev);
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
        bookmarked
          ? 'border-primary-300 bg-primary-50 text-primary-700'
          : 'border-gray-300 bg-white text-gray-700 hover:bg-gray-50'
      }`}
      aria-pressed={bookmarked}
    >
      <Bookmark className={`h-4 w-4 ${bookmarked ? 'fill-current' : ''}`} />
      <span>{bookmarked ? t('post.bookmarked') : t('post.bookmark')}</span>
    </button>
  );
}
