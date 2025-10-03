import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import * as Localization from 'expo-localization';

// Translation files
import ar from './locales/ar.json';
import en from './locales/en.json';

const resources = {
  ar: {
    translation: ar
  },
  en: {
    translation: en
  }
};

i18n
  .use(initReactI18next)
  .init({
    resources,
    lng: Localization.locale.startsWith('ar') ? 'ar' : 'en',
    fallbackLng: 'ar',
    debug: __DEV__,
    
    interpolation: {
      escapeValue: false, // React already does escaping
    },
    
    // RTL Support
    direction: Localization.locale.startsWith('ar') ? 'rtl' : 'ltr',
    
    // Namespace
    defaultNS: 'translation',
    ns: ['translation'],
  });

export default i18n;
