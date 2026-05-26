import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import Card from '../../../components/ui/Card.jsx';
import Input from '../../../components/ui/Input.jsx';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Spinner from '../../../components/ui/Spinner.jsx';
import { useAuth } from '../../../context/AuthContext.jsx';
import AvatarUploader from '../components/AvatarUploader.jsx';
import DeleteAccountModal from '../components/DeleteAccountModal.jsx';

export default function ProfilePage() {
  const { t } = useTranslation();
  const { user, updateUser } = useAuth();
  const [me, setMe] = useState(user);
  const [loading, setLoading] = useState(!user);
  const [editing, setEditing] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState(null);
  const [saving, setSaving] = useState(false);
  const [showDelete, setShowDelete] = useState(false);

  const { register, handleSubmit, reset } = useForm({
    defaultValues: { name: user?.name || '', phone: user?.phone || '' },
  });

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await api.get('/users/me');
        const payload = res.data?.data ?? res.data;
        if (!cancelled) {
          setMe(payload);
          updateUser(payload);
          reset({ name: payload.name || '', phone: payload.phone || '' });
        }
      } catch (err) {
        if (!cancelled) setError(extractErrorMessage(err, t('common.error')));
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onSave = async (data) => {
    setSaving(true);
    setError(null);
    try {
      const res = await api.patch('/users/me', data);
      const payload = res.data?.data ?? res.data;
      setMe(payload);
      updateUser(payload);
      setNotice(t('profile.updated'));
      setEditing(false);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <div className="flex min-h-[40vh] items-center justify-center">
        <Spinner size="lg" />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('profile.title')}</h1>
      {error && (
        <div className="mb-3">
          <Alert variant="error">{error}</Alert>
        </div>
      )}
      {notice && (
        <div className="mb-3">
          <Alert variant="success">{notice}</Alert>
        </div>
      )}

      <Card className="mb-4 p-5">
        <AvatarUploader
          avatarUrl={me?.avatarUrl}
          name={me?.name}
          onUpdated={(payload) => setMe(payload)}
        />
      </Card>

      <Card className="p-5">
        {editing ? (
          <form onSubmit={handleSubmit(onSave)} className="space-y-3">
            <Input label={t('auth.name')} {...register('name')} />
            <Input label={t('auth.phone')} {...register('phone')} maxLength={10} inputMode="numeric" />
            <div className="flex gap-2">
              <Button type="submit" loading={saving}>
                {t('profile.save')}
              </Button>
              <Button
                type="button"
                variant="secondary"
                onClick={() => {
                  setEditing(false);
                  reset({ name: me?.name || '', phone: me?.phone || '' });
                }}
              >
                {t('profile.cancel')}
              </Button>
            </div>
          </form>
        ) : (
          <div className="space-y-2 text-sm">
            <div className="flex justify-between">
              <span className="text-gray-500">{t('auth.name')}</span>
              <span className="font-medium text-gray-900">{me?.name}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">{t('auth.email')}</span>
              <span className="font-medium text-gray-900">{me?.email}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">{t('auth.phone')}</span>
              <span className="font-medium text-gray-900">{me?.phone || '—'}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">{t('auth.pincode')}</span>
              <span className="font-medium text-gray-900">{me?.pincode || '—'}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-500">{t('admin.role')}</span>
              <span className="font-medium text-gray-900">{me?.role}</span>
            </div>
            <div className="pt-3">
              <Button onClick={() => setEditing(true)}>{t('profile.edit')}</Button>
            </div>
          </div>
        )}
      </Card>

      <div className="mt-4 flex flex-wrap gap-4">
        <Link
          to="/profile/posts"
          className="inline-flex items-center text-sm font-medium text-primary-600 hover:text-primary-700"
        >
          {t('profile.myPosts')} →
        </Link>
        <Link
          to="/profile/bookmarks"
          className="inline-flex items-center text-sm font-medium text-primary-600 hover:text-primary-700"
        >
          {t('profile.bookmarks')} →
        </Link>
      </div>

      <div className="mt-8 border-t border-gray-200 pt-6">
        <Button type="button" variant="danger" onClick={() => setShowDelete(true)}>
          {t('profile.deleteAccount')}
        </Button>
      </div>

      <DeleteAccountModal open={showDelete} onClose={() => setShowDelete(false)} />
    </div>
  );
}
