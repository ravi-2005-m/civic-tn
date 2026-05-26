import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Camera } from 'lucide-react';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import Button from '../../../components/ui/Button.jsx';
import Spinner from '../../../components/ui/Spinner.jsx';
import { useAuth } from '../../../context/AuthContext.jsx';

const MAX_BYTES = 5 * 1024 * 1024;

/** Resolve a server-relative URL like "/images/foo.jpg" to a browser-resolvable absolute path. */
function resolveUrl(url) {
  if (typeof url !== 'string' || !url) return url;
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  if (!url.startsWith('/')) return url;
  const base = (api.defaults.baseURL || '/api').replace(/\/$/, '');
  if (url.startsWith(base)) return url;
  return `${base}${url}`;
}

export default function AvatarUploader({ avatarUrl, name, onUpdated }) {
  const { t } = useTranslation();
  const { user, updateUser } = useAuth();
  const inputRef = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);

  const displayUrl = avatarUrl ? resolveUrl(avatarUrl) : null;
  const initial = (name || user?.name || user?.email || '?').trim().charAt(0).toUpperCase();

  const onFile = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setError(null);
    if (file.size > MAX_BYTES) {
      setError(t('post.maxImageSize'));
      if (inputRef.current) inputRef.current.value = '';
      return;
    }
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      const res = await api.post('/users/me/avatar', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      const payload = res.data?.data ?? res.data;
      // Merge new profile into the AuthContext so the navbar refreshes immediately.
      const next = { ...(user || {}), ...payload };
      updateUser(next);
      onUpdated?.(payload);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setUploading(false);
      if (inputRef.current) inputRef.current.value = '';
    }
  };

  return (
    <div className="flex items-center gap-4">
      <div className="relative h-20 w-20 shrink-0 overflow-hidden rounded-full bg-primary-100 ring-2 ring-white">
        {displayUrl ? (
          <img src={displayUrl} alt={name || ''} className="h-full w-full object-cover" />
        ) : (
          <div className="flex h-full w-full items-center justify-center text-2xl font-semibold text-primary-700">
            {initial}
          </div>
        )}
        {uploading && (
          <div className="absolute inset-0 flex items-center justify-center bg-black/40">
            <Spinner size="sm" className="text-white" />
          </div>
        )}
      </div>
      <div>
        <p className="text-sm font-medium text-gray-700">{t('profile.avatar')}</p>
        <div className="mt-1 flex items-center gap-2">
          <Button
            type="button"
            variant="secondary"
            size="sm"
            leftIcon={<Camera className="h-4 w-4" />}
            disabled={uploading}
            onClick={() => inputRef.current?.click()}
          >
            {t('profile.changePhoto')}
          </Button>
          <input
            ref={inputRef}
            type="file"
            accept="image/jpeg,image/png,image/webp"
            className="hidden"
            onChange={onFile}
          />
        </div>
        {error && <p className="mt-1 text-xs text-red-600">{error}</p>}
      </div>
    </div>
  );
}
