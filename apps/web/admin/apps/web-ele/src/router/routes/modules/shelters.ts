import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Shelters',
    path: '/shelters',
    component: () => import('#/views/shelters/index.vue'),
    meta: {
      authority: [Role.SUPER_ADMIN],
      icon: 'lucide:building-2',
      order: 50,
      title: $t('page.shelters.title'),
    },
  },
];

export default routes;
