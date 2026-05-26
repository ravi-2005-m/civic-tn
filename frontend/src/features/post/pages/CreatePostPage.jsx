import { useSearchParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import Card from '../../../components/ui/Card.jsx';
import PostComposer from '../components/PostComposer.jsx';

export default function CreatePostPage() {
  const { t } = useTranslation();
  const [searchParams] = useSearchParams();
  const constituencyId = searchParams.get('constituencyId') || undefined;

  return (
    <div className="mx-auto max-w-2xl px-4 py-6 sm:px-6">
      <h1 className="mb-4 text-2xl font-bold text-gray-900">{t('post.create')}</h1>
      <Card className="p-5">
        <PostComposer defaultConstituencyId={constituencyId} />
      </Card>
    </div>
  );
}
