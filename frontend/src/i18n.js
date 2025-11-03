import { createI18n } from 'vue-i18n';

import en from './locales/en.json';
import ru from './locales/ru.json';
import pl from './locales/pl.json';

const messages = {
    en,
    pl,
    ru
};


const i18n = createI18n({
    legacy: false, 
    locale: 'en', 
    fallbackLocale: 'pl', 
    messages,
});

export default i18n;
