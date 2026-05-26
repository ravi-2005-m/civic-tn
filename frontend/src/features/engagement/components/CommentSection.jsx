import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import { useTranslation } from 'react-i18next';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Spinner from '../../../components/ui/Spinner.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import CommentItem from './CommentItem.jsx';
import { commentSchema } from '../../../lib/validators.js';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import { useAuth } from '../../../context/AuthContext.jsx';

export default function CommentSection({ postId }) {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();
  const [comments, setComments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm({ resolver: yupResolver(commentSchema) });

  const tr = (key) => (key ? t(key) : undefined);

  const load = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.get(`/posts/${postId}/comments`);
      const payload = res.data?.data ?? res.data;
      setComments(Array.isArray(payload) ? payload : payload?.content || []);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (postId) load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [postId]);

  const onSubmit = async (data) => {
    setSubmitting(true);
    setError(null);
    try {
      const res = await api.post(`/posts/${postId}/comments`, { body: data.body });
      const created = res.data?.data ?? res.data;
      setComments((prev) => [created, ...prev]);
      reset();
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSubmitting(false);
    }
  };

  const onDeleted = (id) => setComments((prev) => prev.filter((c) => c.id !== id));

  return (
    <section className="mt-6">
      <h2 className="text-lg font-semibold text-gray-900">{t('post.comments')}</h2>

      {isAuthenticated && (
        <form onSubmit={handleSubmit(onSubmit)} className="mt-3 space-y-2">
          <textarea
            rows={3}
            placeholder={t('post.addComment')}
            className={`block w-full rounded-md border px-3 py-2 text-sm shadow-sm focus:outline-none focus:ring-1 ${
              errors.body
                ? 'border-red-400 focus:border-red-500 focus:ring-red-500'
                : 'border-gray-300 focus:border-primary-500 focus:ring-primary-500'
            }`}
            {...register('body')}
          />
          {errors.body && <p className="text-xs text-red-600">{tr(errors.body.message)}</p>}
          <Button type="submit" loading={submitting} size="sm">
            {t('post.postComment')}
          </Button>
        </form>
      )}

      {error && (
        <div className="mt-3">
          <Alert variant="error">{error}</Alert>
        </div>
      )}

      <div className="mt-4">
        {loading ? (
          <div className="flex justify-center py-6">
            <Spinner />
          </div>
        ) : comments.length === 0 ? (
          <EmptyState title={t('common.empty')} />
        ) : (
          comments.map((c) => <CommentItem key={c.id} comment={c} onDeleted={onDeleted} />)
        )}
      </div>
    </section>
  );
}
