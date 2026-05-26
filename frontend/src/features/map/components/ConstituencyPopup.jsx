import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext.jsx';

export default function ConstituencyPopup({ constituency }) {
  const { t } = useTranslation();
  const { language } = useLanguage();
  if (!constituency) return null;

  const name =
    language === 'ta' && constituency.nameTa
      ? constituency.nameTa
      : constituency.name || constituency.nameEn;

  return (
    <div className="min-w-[180px] space-y-1">
      <p className="text-sm font-semibold text-gray-900">{name}</p>
      {constituency.number && (
        <p className="text-xs text-gray-500">
          {t('constituency.number')} {constituency.number}
          {constituency.district ? ` · ${constituency.district}` : ''}
        </p>
      )}
      <Link
        to={`/constituencies/${constituency.id ?? constituency.number}`}
        className="mt-1 inline-block text-sm font-medium text-primary-600 hover:text-primary-700"
      >
        {t('constituency.viewFeed')} →
      </Link>
    </div>
  );
}
