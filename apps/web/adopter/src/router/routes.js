export default [
  {
    path: '/',
    name: 'discover',
    component: () => import('@/views/discover/index.vue'),
    meta: { title: 'Animals' },
  },
  {
    path: '/animals/:id',
    name: 'animal',
    component: () => import('@/views/animal-detail/index.vue'),
    props: true,
    meta: { title: 'Animal' },
  },
  {
    path: '/animals/:id/apply',
    name: 'apply',
    component: () => import('@/views/apply/index.vue'),
    props: true,
    meta: { title: 'Adoption application', requiresSignIn: true },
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
    path: '/profile/setup',
    name: 'profile-setup',
    component: () => import('@/views/profile-setup/index.vue'),
    meta: { title: 'Your home', bare: true, requiresSignIn: true },
  },
  {
    path: '/saved',
    name: 'favorites',
    component: () => import('@/views/favorites/index.vue'),
    meta: { title: 'Saved animals', requiresSignIn: true },
  },
  {
    path: '/compare',
    name: 'compare',
    component: () => import('@/views/compare/index.vue'),
    meta: { title: 'Compare', requiresSignIn: true },
  },
  {
    path: '/applications',
    name: 'applications',
    component: () => import('@/views/applications/index.vue'),
    meta: { title: 'My applications', requiresSignIn: true },
  },
  {
    path: '/:path(.*)*',
    name: 'not-found',
    component: () => import('@/shared/views/NotFoundView.vue'),
    meta: { title: 'Page not found' },
  },
]
