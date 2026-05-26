import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import Card from '../../../components/ui/Card.jsx';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import Button from '../../../components/ui/Button.jsx';

function formatDate(value) {
  if (!value) return '';
  try {
    return new Date(value).toLocaleString();
  } catch {
    return '';
  }
}

export default function ModerationQueuePage() {
  const { t } = useTranslation();
  const [flags, setFlags] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [busyId, setBusyId] = useState(null);
  const [notice, setNotice] = useState(null);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.get('/admin/moderation/queue');
      const payload = res.data?.data ?? res.data;
      setFlags(Array.isArray(payload) ? payload : payload?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const act = async (id, decision) => {
    setBusyId(id);
    setError(null);
    try {
      await api.patch(`/admin/moderation/flags/${id}`, { decision });
      setFlags((prev) => prev.filter((f) => f.id !== id));
      setNotice(t('admin.actionSuccess'));
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="mx-auto max-w-5xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('admin.moderationTitle')}</h1>
      {notice && (
        <div className="mb-4">
          <Alert variant="success">{notice}</Alert>
        </div>
      )}
      {error && (
        <div className="mb-4">
          <Alert variant="error">{error}</Alert>
        </div>
      )}
      {loading ? (
        <div className="flex justify-center py-12">
          <Spinner size="lg" />
        </div>
      ) : flags.length === 0 ? (
        <EmptyState title={t('admin.noFlags')} />
      ) : (
        <Card className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase tracking-wide text-gray-600">Post</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase tracking-wide text-gray-600">Reason</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase tracking-wide text-gray-600">Reporter</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase tracking-wide text-gray-600">When</th>
                <th className="px-4 py-2 text-right text-xs font-semibold uppercase tracking-wide text-gray-600">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100 bg-white text-sm">
              {flags.map((f) => (
                <tr key={f.id}>
                  <td className="px-4 py-2">
                    {f.postId ? (
                      <Link to={`/posts/${f.postId}`} className="text-primary-600 hover:underline">
                        {f.postTitle || `#${f.postId}`}
                      </Link>
                    ) : (
                      '—'
                    )}
                  </td>
                  <td className="px-4 py-2 text-gray-700">{f.reason}</td>
                  <td className="px-4 py-2 text-gray-700">{f.reporterName || f.reporterEmail || '—'}</td>
                  <td className="px-4 py-2 text-gray-500">{formatDate(f.createdAt)}</td>
                  <td className="px-4 py-2 text-right">
                    <div className="flex justify-end gap-2">
                      <Button
                        size="sm"
                        variant="secondary"
                        loading={busyId === f.id}
                        onClick={() => act(f.id, 'REJECT')}
                      >
                        {t('admin.reject')}
                      </Button>
                      <Button
                        size="sm"
                        variant="danger"
                        loading={busyId === f.id}
                        onClick={() => act(f.id, 'APPROVE')}
                      >
                        {t('admin.approve')}
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
    </div>
  );
}
