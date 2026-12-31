import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Animals',
    path: '/animals',
    component: () => import('#/views/animals/index.vue'),
    meta: {
      authority: [Role.STAFF],
      icon: 'lucide:paw-print',
      keepAlive: true,
      order: 10,
      title: $t('page.animals.title'),
    },
  },
  {
    name: 'AnimalNew',
    path: '/animals/new',
    component: () => import('#/views/animals/new.vue'),
    meta: {
      activePath: '/animals',
      authority: [Role.STAFF],
      hideInMenu: true,
      hideInTab: true,
      title: $t('page.animals.new'),
    },
  },
  {
    name: 'AnimalDetail',
    path: '/animals/:id',
    component: () => import('#/views/animals/detail.vue'),
    meta: {
      activePath: '/animals',
      authority: [Role.STAFF],
      hideInMenu: true,
      title: $t('page.animals.detail'),
    },
  },
];

export default routes;
