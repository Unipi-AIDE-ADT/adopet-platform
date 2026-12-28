import { createRouter, createWebHistory } from 'vue-router'
import { addGuards } from './guards'
import routes from './routes'

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return { ...savedPosition, behavior: 'instant' }
    if (to.hash) return { el: to.hash }
    if (to.path === from.path) return false
    return { top: 0, behavior: 'instant' }
  },
})

addGuards(router)

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · Adopet` : 'Adopet'
})

export default router
