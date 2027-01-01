import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Dashboard',
    path: '/dashboard',
    component: () => import('#/views/dashboard/index.vue'),
    meta: {
      authority: [Role.STAFF],
      icon: 'lucide:layout-dashboard',
      keepAlive: true,
      order: -1,
      title: $t('page.dashboard.title'),
    },
  },
];

export default routes;
