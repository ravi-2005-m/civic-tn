import { useTranslation } from 'react-i18next';
import TnConstituencyMap from '../components/TnConstituencyMap.jsx';

export default function MapPage() {
  const { t } = useTranslation();
  return (
    <div className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-gray-900 sm:text-3xl">{t('app.tagline')}</h1>
        <p className="mt-1 text-gray-600">{t('map.subtitle')}</p>
      </div>
      <TnConstituencyMap />
    </div>
  );
}
