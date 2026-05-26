import { Languages } from 'lucide-react';
import { useLanguage } from '../../context/LanguageContext.jsx';

export default function LanguageToggle({ className = '' }) {
  const { language, toggleLanguage } = useLanguage();
  return (
    <button
      type="button"
      onClick={toggleLanguage}
      className={`inline-flex items-center gap-1 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-50 ${className}`}
      aria-label="Toggle language"
    >
      <Languages className="h-4 w-4" />
      <span className={language === 'en' ? 'font-bold' : ''}>EN</span>
      <span aria-hidden="true">|</span>
      <span className={language === 'ta' ? 'font-bold' : ''}>தமிழ்</span>
    </button>
  );
}
