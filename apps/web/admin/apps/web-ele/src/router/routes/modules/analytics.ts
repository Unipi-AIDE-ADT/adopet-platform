import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Analytics',
    path: '/analytics',
    component: () => import('#/views/analytics/index.vue'),
    meta: {
      authority: [Role.SHELTER_ADMIN, Role.SUPER_ADMIN],
      icon: 'lucide:chart-column',
      order: 40,
      title: $t('page.analytics.title'),
    },
  },
];

export default routes;
