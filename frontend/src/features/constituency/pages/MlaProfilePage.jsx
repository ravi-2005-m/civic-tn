import { useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { User } from 'lucide-react';
import useApi from '../../../hooks/useApi.js';
import Spinner from '../../../components/ui/Spinner.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import Card from '../../../components/ui/Card.jsx';
import Badge from '../../../components/ui/Badge.jsx';
import EmptyState from '../../../components/common/EmptyState.jsx';
import { useLanguage } from '../../../context/LanguageContext.jsx';

export default function MlaProfilePage() {
  const { id } = useParams();
  const { t } = useTranslation();
  const { language } = useLanguage();
  const { data, loading, error } = useApi(`/constituencies/${id}/mla`);

  if (loading) {
    return (
      <div className="flex min-h-[40vh] items-center justify-center">
        <Spinner size="lg" />
      </div>
    );
  }
  if (error) {
    return (
      <div className="mx-auto max-w-2xl p-6">
        <Alert variant="error">{error}</Alert>
      </div>
    );
  }
  if (!data) {
    return (
      <div className="mx-auto max-w-2xl p-6">
        <EmptyState title={t('constituency.noMla')} />
      </div>
    );
  }

  const name = language === 'ta' && data.nameTa ? data.nameTa : data.name || data.nameEn;
  const party = language === 'ta' && data.partyTa ? data.partyTa : data.party || data.partyEn;

  return (
    <div className="mx-auto max-w-2xl px-4 py-6 sm:px-6">
      <Card className="p-6">
        <div className="flex items-center gap-4">
          <div className="flex h-24 w-24 flex-shrink-0 items-center justify-center overflow-hidden rounded-full bg-gray-200">
            {data.photoUrl ? (
              <img src={data.photoUrl} alt={name} className="h-full w-full object-cover" />
            ) : (
              <User className="h-12 w-12 text-gray-400" />
            )}
          </div>
          <div className="min-w-0">
            <p className="text-xs uppercase tracking-wide text-gray-500">{t('constituency.currentMla')}</p>
            <h1 className="text-xl font-bold text-gray-900">{name}</h1>
            {party && (
              <Badge color="bg-accent-100 text-accent-700" className="mt-1">
                {party}
              </Badge>
            )}
          </div>
        </div>
        {data.bio && <p className="mt-4 whitespace-pre-line text-sm text-gray-700">{data.bio}</p>}
      </Card>
    </div>
  );
}
