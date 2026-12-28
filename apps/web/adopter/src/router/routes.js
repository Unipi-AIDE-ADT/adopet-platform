export default [
  {
    path: '/',
    name: 'discover',
    component: () => import('@/views/discover/index.vue'),
    meta: { title: 'Animals' },
  },
  {
    path: '/:path(.*)*',
    name: 'not-found',
    component: () => import('@/shared/views/NotFoundView.vue'),
    meta: { title: 'Page not found' },
  },
]
