import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Shelters',
    path: '/shelters',
    component: () => import('#/views/shelters/index.vue'),
    meta: {
      authority: [Role.ADMIN],
      icon: 'lucide:building-2',
      keepAlive: true,
      order: 50,
      title: $t('page.shelters.title'),
    },
  },
];

export default routes;
