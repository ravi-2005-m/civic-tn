import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import useApi from '../../../hooks/useApi.js';
import useDebounce from '../../../hooks/useDebounce.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Input from '../../../components/ui/Input.jsx';
import Select from '../../../components/ui/Select.jsx';
import Button from '../../../components/ui/Button.jsx';
import SkeletonCard from '../../../components/ui/SkeletonCard.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import ConstituencyHeader from '../components/ConstituencyHeader.jsx';
import PostCard from '../../post/components/PostCard.jsx';
import { POST_STATUSES, POST_CATEGORIES, POST_TYPES } from '../../../lib/constants.js';
import { useAuth } from '../../../context/AuthContext.jsx';
import { useLanguage } from '../../../context/LanguageContext.jsx';

export default function ConstituencyFeedPage() {
  const { id } = useParams();
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();
  const { language } = useLanguage();

  const [status, setStatus] = useState('');
  const [category, setCategory] = useState('');
  const [type, setType] = useState('');
  const [q, setQ] = useState('');
  const [sort, setSort] = useState('recent');
  const [page, setPage] = useState(0);

  const debouncedQ = useDebounce(q, 400);

  const { data: constituency, loading: cLoading, error: cError } = useApi(`/constituencies/${id}`);
  const { data: mla } = useApi(`/constituencies/${id}/mla`);
  const params = { constituencyId: id, page, size: 10 };
  if (status) params.status = status;
  if (category) params.category = category;
  if (type) params.type = type;
  if (debouncedQ && debouncedQ.trim()) params.q = debouncedQ.trim();
  if (sort) params.sort = sort;

  const { data: postsData, loading: pLoading, error: pError } = useApi(
    '/posts',
    { params, deps: [id, status, category, type, debouncedQ, sort, page] }
  );

  const posts = Array.isArray(postsData) ? postsData : postsData?.content || [];
  const totalPages = postsData?.totalPages ?? 1;

  const reset = () => {
    setStatus('');
    setCategory('');
    setType('');
    setQ('');
    setSort('recent');
    setPage(0);
  };

  return (
    <div className="mx-auto max-w-4xl px-4 py-6 sm:px-6">
      {cLoading && (
        <div className="flex justify-center py-6">
          <Spinner size="lg" />
        </div>
      )}
      {cError && <Alert variant="error">{cError}</Alert>}
      {constituency && <ConstituencyHeader constituency={constituency} mla={mla} />}

      <div className="mt-6">
        <Input
          type="search"
          placeholder={t('filter.search')}
          value={q}
          onChange={(e) => {
            setQ(e.target.value);
            setPage(0);
          }}
        />
      </div>

      <div className="mt-3 flex flex-wrap items-end justify-between gap-3">
        <div className="grid flex-1 grid-cols-1 gap-2 sm:grid-cols-2 lg:grid-cols-4">
          <Select
            label={t('filter.status')}
            value={status}
            onChange={(e) => {
              setStatus(e.target.value);
              setPage(0);
            }}
          >
            <option value="">{t('filter.all')}</option>
            {POST_STATUSES.map((s) => (
              <option key={s.value} value={s.value}>
                {language === 'ta' ? s.label_ta : s.label_en}
              </option>
            ))}
          </Select>
          <Select
            label={t('filter.category')}
            value={category}
            onChange={(e) => {
              setCategory(e.target.value);
              setPage(0);
            }}
          >
            <option value="">{t('filter.all')}</option>
            {POST_CATEGORIES.map((c) => (
              <option key={c.value} value={c.value}>
                {language === 'ta' ? c.label_ta : c.label_en}
              </option>
            ))}
          </Select>
          <Select
            label={t('filter.type')}
            value={type}
            onChange={(e) => {
              setType(e.target.value);
              setPage(0);
            }}
          >
            <option value="">{t('filter.all')}</option>
            {POST_TYPES.map((tp) => (
              <option key={tp.value} value={tp.value}>
                {language === 'ta' ? tp.label_ta : tp.label_en}
              </option>
            ))}
          </Select>
          <Select
            label={t('filter.sort')}
            value={sort}
            onChange={(e) => {
              setSort(e.target.value);
              setPage(0);
            }}
          >
            <option value="recent">{t('filter.sortRecent')}</option>
            <option value="oldest">{t('filter.sortOldest')}</option>
            <option value="upvotes">{t('filter.sortUpvotes')}</option>
            <option value="comments">{t('filter.sortComments')}</option>
          </Select>
        </div>
        <div className="flex gap-2">
          <Button variant="secondary" size="sm" onClick={reset}>
            {t('filter.reset')}
          </Button>
          {isAuthenticated && (
            <Link
              to={`/posts/new?constituencyId=${id}`}
              className="inline-flex items-center rounded-md bg-primary-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-primary-700"
            >
              {t('nav.createPost')}
            </Link>
          )}
        </div>
      </div>

      <div className="mt-4">
        {pLoading && (
          <div className="space-y-3">
            <SkeletonCard className="h-24" />
            <SkeletonCard className="h-24" />
            <SkeletonCard className="h-24" />
            <SkeletonCard className="h-24" />
            <SkeletonCard className="h-24" />
          </div>
        )}
        {pError && <Alert variant="error">{pError}</Alert>}
        {!pLoading && !pError && posts.length === 0 && <EmptyState title={t('post.noPosts')} />}

        <div className="space-y-3">
          {posts.map((p) => (
            <PostCard key={p.id} post={p} />
          ))}
        </div>

        {totalPages > 1 && (
          <div className="mt-6 flex items-center justify-center gap-3">
            <Button
              variant="secondary"
              size="sm"
              disabled={page === 0}
              onClick={() => setPage((p) => Math.max(0, p - 1))}
            >
              {t('common.previous')}
            </Button>
            <span className="text-sm text-gray-600">
              {t('common.page')} {page + 1} {t('common.of')} {totalPages}
            </span>
            <Button
              variant="secondary"
              size="sm"
              disabled={page + 1 >= totalPages}
              onClick={() => setPage((p) => p + 1)}
            >
              {t('common.next')}
            </Button>
          </div>
        )}
      </div>
    </div>
  );
}
