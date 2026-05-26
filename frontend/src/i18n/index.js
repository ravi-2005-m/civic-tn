import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from './en.json';
import ta from './ta.json';

const STORAGE_KEY = 'civic_lang';
const savedLang =
  (typeof window !== 'undefined' && window.localStorage.getItem(STORAGE_KEY)) ||
  import.meta.env.VITE_DEFAULT_LANG ||
  'en';

i18n.use(initReactI18next).init({
  resources: {
    en: { translation: en },
    ta: { translation: ta },
  },
  lng: savedLang,
  fallbackLng: 'en',
  interpolation: { escapeValue: false },
  react: { useSuspense: false },
});

export default i18n;
