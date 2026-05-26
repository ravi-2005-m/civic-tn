import { useEffect, useState } from 'react';
import { useForm, Controller } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import { useTranslation } from 'react-i18next';
import { useNavigate, useParams, Link } from 'react-router-dom';
import useApi from '../../../hooks/useApi.js';
import Card from '../../../components/ui/Card.jsx';
import Input from '../../../components/ui/Input.jsx';
import Select from '../../../components/ui/Select.jsx';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Spinner from '../../../components/ui/Spinner.jsx';
import ImageUploader from '../components/ImageUploader.jsx';
import { postSchema } from '../../../lib/validators.js';
import { POST_TYPES, POST_CATEGORIES } from '../../../lib/constants.js';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import { useLanguage } from '../../../context/LanguageContext.jsx';

export default function EditPostPage() {
  const { id } = useParams();
  const { t } = useTranslation();
  const { language } = useLanguage();
  const navigate = useNavigate();

  const { data: post, loading, error } = useApi(`/posts/${id}`);

  const [submitting, setSubmitting] = useState(false);
  const [serverError, setServerError] = useState(null);
  const [images, setImages] = useState([]);

  const {
    register,
    handleSubmit,
    control,
    reset,
    formState: { errors },
  } = useForm({
    resolver: yupResolver(postSchema),
    defaultValues: {
      title: '',
      body: '',
      type: POST_TYPES[0]?.value ?? 'GRIEVANCE',
      category: POST_CATEGORIES[0]?.value ?? 'OTHER',
      anonymous: false,
    },
  });

  // Once the post loads, populate the form and seed the image list.
  useEffect(() => {
    if (!post) return;
    reset({
      title: post.title ?? '',
      body: post.body ?? '',
      type: post.type ?? POST_TYPES[0]?.value ?? 'GRIEVANCE',
      category: post.category ?? POST_CATEGORIES[0]?.value ?? 'OTHER',
      anonymous: !!post.anonymous,
    });
    const existing = Array.isArray(post.images)
      ? post.images.map((img) => img.url).filter(Boolean)
      : Array.isArray(post.imageUrls)
        ? post.imageUrls
        : [];
    setImages(existing);
  }, [post, reset]);

  const tr = (key) => (key ? t(key) : undefined);

  const onSubmit = async (data) => {
    setServerError(null);
    setSubmitting(true);
    try {
      const payload = { ...data, imageUrls: images };
      await api.put(`/posts/${id}`, payload);
      navigate(`/posts/${id}`);
    } catch (err) {
      setServerError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="flex min-h-[40vh] items-center justify-center">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error) {
    const status = /404/.test(error) ? 404 : /403/.test(error) ? 403 : null;
    const msg =
      status === 403
        ? t('post.notAllowedEdit')
        : status === 404
          ? t('common.notFound')
          : error;
    return (
      <div className="mx-auto max-w-2xl px-4 py-6 sm:px-6">
        <Alert variant="error">{msg}</Alert>
        <div className="mt-4">
          <Link to="/" className="text-sm text-primary-600 hover:underline">
            {t('common.goHome')}
          </Link>
        </div>
      </div>
    );
  }

  if (!post) return null;

  return (
    <div className="mx-auto max-w-2xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('post.editTitle')}</h1>
      <Card className="p-5">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
          {serverError && <Alert variant="error">{serverError}</Alert>}

          <Input
            label={t('post.title')}
            error={tr(errors.title?.message)}
            {...register('title')}
          />

          <div className="grid gap-4 sm:grid-cols-2">
            <Select label={t('post.type')} error={tr(errors.type?.message)} {...register('type')}>
              {POST_TYPES.map((tp) => (
                <option key={tp.value} value={tp.value}>
                  {language === 'ta' ? tp.label_ta : tp.label_en}
                </option>
              ))}
            </Select>
            <Select
              label={t('post.category')}
              error={tr(errors.category?.message)}
              {...register('category')}
            >
              {POST_CATEGORIES.map((c) => (
                <option key={c.value} value={c.value}>
                  {language === 'ta' ? c.label_ta : c.label_en}
                </option>
              ))}
            </Select>
          </div>

          <div>
            <label htmlFor="body" className="mb-1 block text-sm font-medium text-gray-700">
              {t('post.body')}
            </label>
            <textarea
              id="body"
              rows={6}
              className={`block w-full rounded-md border ${errors.body ? 'border-red-400 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary-500 focus:ring-primary-500'} px-3 py-2 text-sm shadow-sm focus:outline-none focus:ring-1`}
              {...register('body')}
            />
            {errors.body && <p className="mt-1 text-xs text-red-600">{tr(errors.body.message)}</p>}
          </div>

          <ImageUploader value={images} onChange={setImages} />

          <Controller
            control={control}
            name="anonymous"
            render={({ field }) => (
              <label className="flex items-center gap-2 text-sm text-gray-700">
                <input
                  type="checkbox"
                  checked={!!field.value}
                  onChange={(e) => field.onChange(e.target.checked)}
                  className="h-4 w-4 rounded border-gray-300 text-primary-600 focus:ring-primary-500"
                />
                {t('post.anonymous')}
              </label>
            )}
          />

          <Button type="submit" loading={submitting} className="w-full sm:w-auto">
            {submitting ? t('post.submitting') : t('post.update')}
          </Button>
        </form>
      </Card>
    </div>
  );
}
