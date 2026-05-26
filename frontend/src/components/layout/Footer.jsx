import { useTranslation } from 'react-i18next';

export default function Footer() {
  const { t } = useTranslation();
  const year = new Date().getFullYear();
  return (
    <footer className="border-t border-gray-200 bg-white">
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-2 px-4 py-4 text-sm text-gray-600 sm:flex-row sm:px-6">
        <p>{t('app.footer')}</p>
        <p>{t('app.copyright', { year })}</p>
      </div>
    </footer>
  );
}
