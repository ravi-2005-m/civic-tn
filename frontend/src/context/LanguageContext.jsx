import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import i18n from '../i18n/index.js';

const STORAGE_KEY = 'civic_lang';
const LanguageContext = createContext(null);

export function LanguageProvider({ children }) {
  const [language, setLanguage] = useState(i18n.language || 'en');

  useEffect(() => {
    document.documentElement.lang = language;
  }, [language]);

  const changeLanguage = useCallback(async (lang) => {
    await i18n.changeLanguage(lang);
    localStorage.setItem(STORAGE_KEY, lang);
    setLanguage(lang);
  }, []);

  const toggleLanguage = useCallback(() => {
    const next = language === 'en' ? 'ta' : 'en';
    changeLanguage(next);
  }, [language, changeLanguage]);

  const value = { language, changeLanguage, toggleLanguage };
  return <LanguageContext.Provider value={value}>{children}</LanguageContext.Provider>;
}

export function useLanguage() {
  const ctx = useContext(LanguageContext);
  if (!ctx) throw new Error('useLanguage must be used inside LanguageProvider');
  return ctx;
}
