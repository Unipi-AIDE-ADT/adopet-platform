import Api from '@/api'

export const MAX_COMPARE = 3

let changes = 0    // counts saves and removals, to notice a list that was loaded before one of them

export default {
  namespaced: true,

  state: () => ({
    ids: [],         // all saved animals; fills the hearts and the number in the header
    items: [],       // [{ animal, score }] for the Saved page
    selected: [],    // ids chosen on the Saved page to compare
    sending: [],     // ids being saved or removed right now; their buttons wait
  }),

  getters: {
    isSaved: (state) => (id) => state.ids.includes(id),
    isSending: (state) => (id) => state.sending.includes(id),
    selectionFull: (state) => state.selected.length >= MAX_COMPARE,
  },

  mutations: {
    loaded(state, items) {
      state.items = items
      state.ids = items.map((item) => item.animal.id)
      state.selected = state.selected.filter((id) => state.ids.includes(id))
    },
    saved(state, id) {
      if (!state.ids.includes(id)) state.ids.unshift(id)
    },
    removed(state, id) {
      state.ids = state.ids.filter((other) => other !== id)
      state.items = state.items.filter((item) => item.animal.id !== id)
      state.selected = state.selected.filter((other) => other !== id)
    },
    select(state, { id, on }) {
      state.selected = state.selected.filter((other) => other !== id)
      if (on && state.selected.length < MAX_COMPARE) state.selected.push(id)
    },
    clearSelection(state) {
      state.selected = []
    },
    sendStarted(state, id) {
      state.sending.push(id)
    },
    sendEnded(state, id) {
      state.sending = state.sending.filter((other) => other !== id)
    },
    reset(state) {
      Object.assign(state, { ids: [], items: [], selected: [], sending: [] })
    },
  },

  actions: {
    async load({ commit, dispatch, rootState }) {
      const userId = rootState.auth.user?.id
      const before = changes
      const items = await Api.favorites.list()
      if (rootState.auth.user?.id !== userId) return
      if (before !== changes) return dispatch('load')    // saved or removed one meanwhile
      commit('loaded', items)
    },

    /** Saves the animal, or removes it when it is saved already. */
    async toggle({ commit, getters }, id) {
      if (getters.isSending(id)) return
      const saved = getters.isSaved(id)
      commit('sendStarted', id)
      try {
        await (saved ? Api.favorites.unsave(id) : Api.favorites.save(id))
        changes += 1
        commit(saved ? 'removed' : 'saved', id)
      } finally {
        commit('sendEnded', id)
      }
    },
  },
}
