import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Dashboard',
    path: '/dashboard',
    component: () => import('#/views/dashboard/index.vue'),
    meta: {
      affixTab: true,
      authority: [Role.SHELTER_ADMIN],
      icon: 'lucide:layout-dashboard',
      order: -1,
      title: $t('page.dashboard.title'),
    },
  },
];

export default routes;
