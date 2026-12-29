import Api from '@/api'

export default {
  namespaced: true,

  state: () => ({
    userId: null,         // whose recommendations these are
    forYou: [],           // [{ animal, score, reasons }]
    alsoLiked: [],        // [{ animal, score, reasons }]
    adoptedBreeds: [],    // names of breeds that similar adopters adopted
  }),

  mutations: {
    reset(state, userId) {
      Object.assign(state, { userId, forYou: [], alsoLiked: [], adoptedBreeds: [] })
    },
    set(state, lists) {
      Object.assign(state, lists)
    },
  },

  actions: {
    async loadForYou({ dispatch }) {
      await Promise.all([
        dispatch('load', async () => ({ forYou: await Api.recommendations.forYou() })),
        dispatch('load', async () => {
          const tastes = await Api.recommendations.adoptersLikeYou()
          return { adoptedBreeds: tastes.filter((taste) => taste.kind === 'BREED').slice(0, 3).map((taste) => taste.name) }
        }),
      ])
    },

    async loadAlsoLiked({ dispatch }) {
      await dispatch('load', async () => ({ alsoLiked: await Api.recommendations.alsoLiked() }))
    },

    /** The old list stays visible while the new one loads, but never the list of another user. */
    async load({ commit, state, rootState }, request) {
      const userId = rootState.auth.user?.id ?? null
      if (state.userId !== userId) commit('reset', userId)
      if (!userId) return
      try {
        const lists = await request()
        if (rootState.auth.user?.id === userId) commit('set', lists)
      } catch {
        // Recommendations are an extra: without them the page simply doesn't show the row.
      }
    },
  },
}
