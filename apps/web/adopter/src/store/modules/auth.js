import Api from '@/api'
import { sessionEnded, sessionStarted } from '@/shared/utils/interceptors'

let restoring = null

export default {
  namespaced: true,

  state: () => ({
    user: null,    // { id, email, name, role }, or null for a guest
  }),

  getters: {
    isSignedIn: (state) => state.user !== null,
  },

  mutations: {
    setUser(state, user) {
      state.user = user
    },
  },

  actions: {
    /** Asks the API once, when the app opens, whether this browser is still signed in. */
    restore({ dispatch }) {
      restoring ??= Api.auth.refresh()
        .then((user) => dispatch('start', user))
        .catch((error) => {
          // 401 means a guest. After any other error, ask again on the next page change.
          if (error.status !== 401) restoring = null
        })
      return restoring
    },

    async signIn({ dispatch }, { email, password }) {
      await dispatch('start', await Api.auth.login(email, password))
    },

    async register({ dispatch }, { name, email, password }) {
      await Api.auth.register({ name, email, password })
      await dispatch('signIn', { email, password })
    },

    async signOut({ dispatch }) {
      await Api.auth.logout()
      dispatch('end')
    },

    start({ commit, dispatch }, user) {
      // The admin console on the same address shares its cookies; its users are guests here.
      if (user.role !== 'ADOPTER') return
      sessionStarted()
      commit('setUser', user)
      // Fills the hearts in the background. If it fails, the Saved page shows the error.
      dispatch('favorites/load', null, { root: true }).catch(() => {})
    },

    end({ commit }) {
      sessionEnded()
      commit('setUser', null)
      commit('favorites/reset', null, { root: true })
      commit('applications/reset', null, { root: true })
    },
  },
}
