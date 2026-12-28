import { onSessionExpired } from '@/shared/utils/interceptors'
import store from '@/store'

/** Only addresses inside the app: "/saved" is fine, "//other-site.com" is not. */
export function safeRedirect(path) {
  return typeof path === 'string' && /^\/(?![/\\])/.test(path) ? path : '/'
}

export function addGuards(router) {
  router.beforeEach(async (to) => {
    await store.dispatch('auth/restore')
    const signedIn = store.getters['auth/isSignedIn']

    if (to.meta.requiresSignIn && !signedIn) {
      return { name: 'sign-in', query: { redirect: to.fullPath } }
    }
    if (to.meta.guestOnly && signedIn) {
      return safeRedirect(to.query.redirect)
    }
  })

  onSessionExpired(() => {
    store.dispatch('auth/end')
    const page = router.currentRoute.value
    if (page.meta.requiresSignIn) {
      router.replace({ name: 'sign-in', query: { redirect: page.fullPath } })
    }
  })
}
