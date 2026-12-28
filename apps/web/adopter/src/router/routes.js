export default [
  {
    path: '/',
    name: 'discover',
    component: () => import('@/views/discover/index.vue'),
    meta: { title: 'Animals' },
  },
  {
    path: '/auth',
    name: 'sign-in',
    component: () => import('@/views/auth/index.vue'),
    meta: { title: 'Sign in', bare: true, guestOnly: true },
  },
  {
    path: '/auth/register',
    name: 'register',
    component: () => import('@/views/auth/index.vue'),
    meta: { title: 'Create an account', bare: true, guestOnly: true },
  },
  {
    path: '/:path(.*)*',
    name: 'not-found',
    component: () => import('@/shared/views/NotFoundView.vue'),
    meta: { title: 'Page not found' },
  },
]
