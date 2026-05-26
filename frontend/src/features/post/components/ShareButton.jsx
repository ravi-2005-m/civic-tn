import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Share2 } from 'lucide-react';

export default function ShareButton({ postId, title = '' }) {
  const { t } = useTranslation();
  const [open, setOpen] = useState(false);
  const [copied, setCopied] = useState(false);
  const wrapperRef = useRef(null);
  const copyTimerRef = useRef(null);

  const url =
    typeof window !== 'undefined' && window.location?.origin
      ? `${window.location.origin}/posts/${postId}`
      : `/posts/${postId}`;
  const shareText = `${title || ''} ${url}`.trim();

  useEffect(() => {
    if (!open) return undefined;
    const handleClick = (e) => {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClick);
    return () => document.removeEventListener('mousedown', handleClick);
  }, [open]);

  useEffect(
    () => () => {
      if (copyTimerRef.current) clearTimeout(copyTimerRef.current);
    },
    []
  );

  const handleCopy = async () => {
    try {
      if (navigator?.clipboard?.writeText) {
        await navigator.clipboard.writeText(url);
      }
      setCopied(true);
      if (copyTimerRef.current) clearTimeout(copyTimerRef.current);
      copyTimerRef.current = setTimeout(() => setCopied(false), 2000);
    } catch {
      // ignore — best-effort copy
    } finally {
      setOpen(false);
    }
  };

  const whatsappUrl = `https://wa.me/?text=${encodeURIComponent(shareText)}`;
  const twitterUrl = `https://twitter.com/intent/tweet?text=${encodeURIComponent(
    (title ? `${title} ` : '') + url
  )}`;
  const emailUrl = `mailto:?subject=${encodeURIComponent(title || '')}&body=${encodeURIComponent(url)}`;

  const itemClass = 'block w-full px-3 py-2 text-left text-sm hover:bg-gray-100';

  return (
    <div ref={wrapperRef} className="relative inline-block">
      <button
        type="button"
        onClick={() => setOpen((o) => !o)}
        aria-haspopup="menu"
        aria-expanded={open}
        className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 transition hover:bg-gray-50"
      >
        <Share2 className="h-4 w-4" />
        <span>{t('post.share')}</span>
      </button>

      {open && (
        <div
          role="menu"
          className="absolute right-0 mt-1 w-44 rounded-md border bg-white shadow-lg z-10"
        >
          <button type="button" onClick={handleCopy} className={itemClass} role="menuitem">
            {t('post.shareCopy')}
          </button>
          <a
            href={whatsappUrl}
            target="_blank"
            rel="noreferrer"
            className={itemClass}
            role="menuitem"
            onClick={() => setOpen(false)}
          >
            {t('post.shareWhatsapp')}
          </a>
          <a
            href={twitterUrl}
            target="_blank"
            rel="noreferrer"
            className={itemClass}
            role="menuitem"
            onClick={() => setOpen(false)}
          >
            {t('post.shareTwitter')}
          </a>
          <a
            href={emailUrl}
            className={itemClass}
            role="menuitem"
            onClick={() => setOpen(false)}
          >
            {t('post.shareEmail')}
          </a>
        </div>
      )}

      {copied && (
        <span className="absolute left-0 top-full mt-1 whitespace-nowrap text-xs font-medium text-emerald-600">
          {t('post.shareCopied')}
        </span>
      )}
    </div>
  );
}
