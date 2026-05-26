import { useEffect, useRef, useState, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { Bell } from 'lucide-react';
import api from '../../lib/axios.js';

const POLL_INTERVAL_MS = 60 * 1000;
const DROPDOWN_PAGE_SIZE = 10;

function formatRelative(value) {
  if (!value) return '';
  try {
    const d = new Date(value);
    const diff = Math.max(0, Date.now() - d.getTime());
    const mins = Math.floor(diff / 60000);
    if (mins < 1) return 'just now';
    if (mins < 60) return `${mins}m ago`;
    const hrs = Math.floor(mins / 60);
    if (hrs < 24) return `${hrs}h ago`;
    const days = Math.floor(hrs / 24);
    return `${days}d ago`;
  } catch {
    return '';
  }
}

export default function NotificationBell() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);
  const [open, setOpen] = useState(false);
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const wrapperRef = useRef(null);

  // Poll unread count
  useEffect(() => {
    let cancelled = false;
    const fetchCount = async () => {
      try {
        const res = await api.get('/users/me/notifications/unread-count');
        const payload = res.data?.data ?? res.data;
        if (!cancelled && typeof payload?.count === 'number') {
          setUnread(payload.count);
        }
      } catch {
        // Silent — networking blips shouldn't disrupt the rest of the UI.
      }
    };
    fetchCount();
    const id = setInterval(fetchCount, POLL_INTERVAL_MS);
    return () => {
      cancelled = true;
      clearInterval(id);
    };
  }, []);

  // Close dropdown on outside click
  useEffect(() => {
    if (!open) return undefined;
    const onClick = (e) => {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) setOpen(false);
    };
    document.addEventListener('mousedown', onClick);
    return () => document.removeEventListener('mousedown', onClick);
  }, [open]);

  const loadItems = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get('/users/me/notifications', {
        params: { page: 0, size: DROPDOWN_PAGE_SIZE },
      });
      const payload = res.data?.data ?? res.data;
      const list = Array.isArray(payload) ? payload : payload?.content || [];
      setItems(list);
    } catch {
      setItems([]);
    } finally {
      setLoading(false);
    }
  }, []);

  const toggle = () => {
    const next = !open;
    setOpen(next);
    if (next) loadItems();
  };

  const handleItemClick = async (n) => {
    setOpen(false);
    // Optimistic: clear the badge straight away. Then mark-all-read on the server.
    setUnread(0);
    setItems((prev) => prev.map((it) => ({ ...it, read: true })));
    try {
      await api.post('/users/me/notifications/read-all');
    } catch {
      // Non-fatal; counter will resync on next poll.
    }
    if (n?.link) navigate(n.link);
  };

  const handleMarkAllRead = async () => {
    setUnread(0);
    setItems((prev) => prev.map((it) => ({ ...it, read: true })));
    try {
      await api.post('/users/me/notifications/read-all');
    } catch {
      // ignore
    }
  };

  return (
    <div className="relative" ref={wrapperRef}>
      <button
        type="button"
        onClick={toggle}
        className="relative inline-flex items-center rounded-md p-2 text-gray-600 hover:bg-gray-100 hover:text-gray-900"
        aria-label={t('nav.notifications')}
        aria-haspopup="true"
        aria-expanded={open}
      >
        <Bell className="h-5 w-5" />
        {unread > 0 && (
          <span className="absolute -right-0.5 -top-0.5 inline-flex h-4 min-w-[1rem] items-center justify-center rounded-full bg-red-600 px-1 text-[10px] font-semibold text-white">
            {unread > 9 ? '9+' : unread}
          </span>
        )}
      </button>
      {open && (
        <div className="absolute right-0 z-50 mt-2 w-80 overflow-hidden rounded-md border border-gray-200 bg-white shadow-lg">
          <div className="flex items-center justify-between border-b border-gray-100 px-3 py-2">
            <span className="text-sm font-semibold text-gray-800">{t('nav.notifications')}</span>
            <button
              type="button"
              className="text-xs font-medium text-primary-600 hover:text-primary-700 disabled:opacity-50"
              onClick={handleMarkAllRead}
              disabled={unread === 0}
            >
              {t('notifications.markAllRead')}
            </button>
          </div>
          <div className="max-h-96 overflow-y-auto">
            {loading && (
              <div className="px-3 py-4 text-center text-sm text-gray-500">{t('common.loading')}</div>
            )}
            {!loading && items.length === 0 && (
              <div className="px-3 py-6 text-center text-sm text-gray-500">{t('notifications.empty')}</div>
            )}
            {!loading &&
              items.map((n) => (
                <button
                  key={n.id}
                  type="button"
                  onClick={() => handleItemClick(n)}
                  className={`flex w-full flex-col items-start gap-0.5 border-b border-gray-50 px-3 py-2 text-left hover:bg-gray-50 ${
                    n.read ? '' : 'bg-primary-50/40'
                  }`}
                >
                  <span className="text-sm font-medium text-gray-900">{n.title}</span>
                  {n.body && <span className="text-xs text-gray-600">{n.body}</span>}
                  <span className="text-[10px] text-gray-400">{formatRelative(n.createdAt)}</span>
                </button>
              ))}
          </div>
        </div>
      )}
    </div>
  );
}
