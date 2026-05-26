import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useLanguage } from '../../../context/LanguageContext.jsx';
import MlaCard from './MlaCard.jsx';

export default function ConstituencyHeader({ constituency, mla }) {
  const { t } = useTranslation();
  const { language } = useLanguage();
  if (!constituency) return null;

  const name =
    language === 'ta' && constituency.nameTa
      ? constituency.nameTa
      : constituency.name || constituency.nameEn;

  return (
    <div className="grid gap-4 md:grid-cols-3">
      <div className="md:col-span-2">
        <p className="text-xs uppercase tracking-wide text-gray-500">
          {t('constituency.number')} {constituency.number}
          {constituency.district && (
            <>
              {' '}
              · {t('constituency.district')}: {constituency.district}
            </>
          )}
        </p>
        <h1 className="mt-1 text-2xl font-bold text-gray-900 sm:text-3xl">{name}</h1>
        <div className="mt-3">
          <Link
            to={`/constituencies/${constituency.id ?? constituency.number}/mla`}
            className="text-sm font-medium text-primary-600 hover:text-primary-700"
          >
            {t('constituency.viewMla')} →
          </Link>
        </div>
      </div>
      <MlaCard mla={mla} />
    </div>
  );
}
