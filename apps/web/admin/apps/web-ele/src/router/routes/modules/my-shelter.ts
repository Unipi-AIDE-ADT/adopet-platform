import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'MyShelter',
    path: '/my-shelter',
    component: () => import('#/views/my-shelter/index.vue'),
    meta: {
      authority: [Role.SHELTER_ADMIN],
      icon: 'lucide:house',
      order: 30,
      title: $t('page.myShelter.title'),
    },
  },
];

export default routes;
