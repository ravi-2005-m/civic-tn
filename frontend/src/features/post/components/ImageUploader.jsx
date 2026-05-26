import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ImagePlus, X } from 'lucide-react';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import Spinner from '../../../components/ui/Spinner.jsx';

const MAX_IMAGES = 3;
const MAX_BYTES = 5 * 1024 * 1024;

export default function ImageUploader({ value = [], onChange }) {
  const { t } = useTranslation();
  const inputRef = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);

  const uploadFile = async (file) => {
    const formData = new FormData();
    formData.append('file', file);
    const res = await api.post('/posts/upload-image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    const payload = res.data?.data ?? res.data;
    const url = payload.url || payload.imageUrl || payload;
    // Backend returns a path like "/images/uuid.jpg"; prefix with the API base
    // so browsers resolve it correctly through the dev proxy or production base URL.
    if (typeof url === 'string' && url.startsWith('/')) {
      const base = (api.defaults.baseURL || '/api').replace(/\/$/, '');
      if (!url.startsWith(base)) return `${base}${url}`;
    }
    return url;
  };

  const handleFiles = async (files) => {
    setError(null);
    const incoming = Array.from(files);
    if (value.length + incoming.length > MAX_IMAGES) {
      setError(t('post.uploadImages'));
      return;
    }
    for (const file of incoming) {
      if (file.size > MAX_BYTES) {
        setError(t('post.maxImageSize'));
        return;
      }
    }
    setUploading(true);
    try {
      const uploaded = [];
      for (const file of incoming) {
        // eslint-disable-next-line no-await-in-loop
        const url = await uploadFile(file);
        uploaded.push(url);
      }
      onChange?.([...value, ...uploaded]);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setUploading(false);
      if (inputRef.current) inputRef.current.value = '';
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    if (e.dataTransfer?.files?.length) handleFiles(e.dataTransfer.files);
  };

  const removeAt = (idx) => {
    const next = value.filter((_, i) => i !== idx);
    onChange?.(next);
  };

  return (
    <div>
      <p className="mb-1 block text-sm font-medium text-gray-700">{t('post.uploadImages')}</p>
      <div
        onDragOver={(e) => e.preventDefault()}
        onDrop={handleDrop}
        onClick={() => inputRef.current?.click()}
        className="flex cursor-pointer flex-col items-center justify-center gap-2 rounded-md border-2 border-dashed border-gray-300 bg-gray-50 px-4 py-6 text-center hover:border-primary-400"
      >
        {uploading ? <Spinner /> : <ImagePlus className="h-6 w-6 text-gray-400" />}
        <p className="text-sm text-gray-600">{t('post.dropImages')}</p>
        <p className="text-xs text-gray-400">{t('post.maxImageSize')}</p>
        <input
          ref={inputRef}
          type="file"
          accept="image/*"
          multiple
          className="hidden"
          onChange={(e) => handleFiles(e.target.files)}
        />
      </div>
      {error && <p className="mt-1 text-xs text-red-600">{error}</p>}
      {value.length > 0 && (
        <div className="mt-3 grid grid-cols-3 gap-2">
          {value.map((url, idx) => (
            <div key={url} className="relative">
              <img src={url} alt="" className="h-24 w-full rounded-md object-cover" />
              <button
                type="button"
                onClick={() => removeAt(idx)}
                className="absolute right-1 top-1 rounded-full bg-white/90 p-1 text-gray-700 hover:bg-white"
                aria-label="Remove image"
              >
                <X className="h-3.5 w-3.5" />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
