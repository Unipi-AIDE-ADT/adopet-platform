import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Applications',
    path: '/applications',
    component: () => import('#/views/applications/index.vue'),
    meta: {
      authority: [Role.SHELTER_ADMIN],
      icon: 'lucide:file-check-2',
      order: 20,
      title: $t('page.applications.title'),
    },
  },
  {
    name: 'ApplicationDetail',
    path: '/applications/:id',
    component: () => import('#/views/applications/detail.vue'),
    meta: {
      activePath: '/applications',
      authority: [Role.SHELTER_ADMIN],
      hideInMenu: true,
      title: $t('page.applications.detail'),
    },
  },
];

export default routes;
