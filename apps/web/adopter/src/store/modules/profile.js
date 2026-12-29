import Api from '@/api'

export default {
  namespaced: true,

  state: () => ({
    complete: false,    // enough to calculate matches and to apply
    value: null,        // the profile in the API's shape, or null when there is none
  }),

  mutations: {
    setProfile(state, { complete, profile }) {
      state.complete = complete
      state.value = profile
    },
  },

  actions: {
    async load({ commit }) {
      commit('setProfile', await Api.profile.get())
    },

    async save({ commit }, profile) {
      commit('setProfile', await Api.profile.save(profile))
      commit('animals/outdated', null, { root: true })    // the match percentages have changed
    },
  },
}
