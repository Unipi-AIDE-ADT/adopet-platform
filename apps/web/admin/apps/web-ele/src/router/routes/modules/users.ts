import type { RouteRecordRaw } from 'vue-router';

import { Role } from '#/constants/roles';
import { $t } from '#/locales';

const routes: RouteRecordRaw[] = [
  {
    name: 'Users',
    path: '/users',
    component: () => import('#/views/users/index.vue'),
    meta: {
      authority: [Role.SUPER_ADMIN],
      icon: 'lucide:users',
      order: 60,
      title: $t('page.users.title'),
    },
  },
];

export default routes;
