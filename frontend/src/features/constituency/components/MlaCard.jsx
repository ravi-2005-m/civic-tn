import { useTranslation } from 'react-i18next';
import { User } from 'lucide-react';
import { useLanguage } from '../../../context/LanguageContext.jsx';
import Card from '../../../components/ui/Card.jsx';
import Badge from '../../../components/ui/Badge.jsx';

export default function MlaCard({ mla }) {
  const { t } = useTranslation();
  const { language } = useLanguage();

  if (!mla) {
    return (
      <Card className="p-4">
        <p className="text-sm text-gray-500">{t('constituency.noMla')}</p>
      </Card>
    );
  }

  const name = language === 'ta' && mla.nameTa ? mla.nameTa : mla.name || mla.nameEn;
  const party = language === 'ta' && mla.partyTa ? mla.partyTa : mla.party || mla.partyEn;

  return (
    <Card className="flex items-center gap-4 p-4">
      <div className="flex h-16 w-16 flex-shrink-0 items-center justify-center overflow-hidden rounded-full bg-gray-200">
        {mla.photoUrl ? (
          <img src={mla.photoUrl} alt={name} className="h-full w-full object-cover" />
        ) : (
          <User className="h-8 w-8 text-gray-400" />
        )}
      </div>
      <div className="min-w-0">
        <p className="text-xs uppercase tracking-wide text-gray-500">{t('constituency.currentMla')}</p>
        <p className="truncate text-base font-semibold text-gray-900">{name}</p>
        {party && (
          <Badge color="bg-accent-100 text-accent-700" className="mt-1">
            {party}
          </Badge>
        )}
      </div>
    </Card>
  );
}
