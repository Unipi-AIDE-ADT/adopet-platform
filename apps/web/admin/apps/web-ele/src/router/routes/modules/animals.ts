import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Animals',
    path: '/animals',
    component: () => import('#/views/animals/index.vue'),
    meta: {
      authority: [Role.SHELTER_ADMIN],
      icon: 'lucide:paw-print',
      order: 10,
      title: $t('page.animals.title'),
    },
  },
  {
    name: 'AnimalDetail',
    path: '/animals/:id',
    component: () => import('#/views/animals/detail.vue'),
    meta: {
      activePath: '/animals',
      authority: [Role.SHELTER_ADMIN],
      hideInMenu: true,
      title: $t('page.animals.detail'),
    },
  },
];

export default routes;
