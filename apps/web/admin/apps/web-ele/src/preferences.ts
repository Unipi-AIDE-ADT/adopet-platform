import {
  appCopyrightPreferences,
  defineOverridesPreferences,
} from '@vben/preferences';

const logo = `${import.meta.env.BASE_URL}logo.svg`;

/**
 * Settings that differ from Vben's defaults. The browser remembers them:
 * after a change here, clear the site's storage to see it.
 */
export const overridesPreferences = defineOverridesPreferences({
  app: {
    defaultAvatar: logo,
    enablePreferences: false,
    locale: 'en-US',
    name: import.meta.env.VITE_APP_TITLE,
    timezone: 'Europe/Rome',
  },
  copyright: {
    ...appCopyrightPreferences,
    companyName: 'Adopet',
    companySiteLink: '',
    date: '2026',
    icp: '',
    icpLink: '',
  },
  logo: { source: logo },
  shortcutKeys: { globalLockScreen: false, globalPreferences: false },
  theme: {
    colorPrimary: 'hsl(211 91% 39%)',
    mode: 'light',
    radius: '0.25',
    semiDarkSidebar: true,
  },
  widget: {
    globalSearch: false,
    languageToggle: false,
    lockScreen: false,
    notification: false,
    timezone: false,
  },
});
