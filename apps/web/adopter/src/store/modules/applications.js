import Api from '@/api'

export default {
  namespaced: true,

  state: () => ({
    items: [],
    loaded: false,    // false again after a change, so the next page asks the API
  }),

  getters: {
    /** Whether the user waits for a decision about this animal. */
    isPending: (state) => (animalId) =>
      state.items.some((item) => item.animal.id === animalId && item.status === 'PENDING'),
  },

  mutations: {
    loaded(state, items) {
      state.items = items
      state.loaded = true
    },
    outdated(state) {
      state.loaded = false
    },
    reset(state) {
      Object.assign(state, { items: [], loaded: false })
    },
  },

  actions: {
    async load({ commit, rootState }) {
      const userId = rootState.auth.user?.id
      const items = await Api.applications.list()
      if (rootState.auth.user?.id === userId) commit('loaded', items)
    },

    /** For pages that only need to know about pending applications. */
    async loadOnce({ dispatch, state }) {
      if (!state.loaded) await dispatch('load')
    },

    async submit({ commit }, application) {
      const result = await Api.applications.submit(application)
      commit('outdated')
      commit('animals/outdated', null, { root: true })    // the animal is reserved now
      return result
    },

    async withdraw({ commit, dispatch }, id) {
      await Api.applications.withdraw(id)
      commit('animals/outdated', null, { root: true })    // the animal may be available again
      await dispatch('load')
    },
  },
}
