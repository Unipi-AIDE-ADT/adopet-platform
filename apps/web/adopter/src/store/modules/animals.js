import Api from '@/api'
import { currentPlace, rememberedPlace } from '@/shared/utils/location'

const PAGE_SIZE = 24               // fills rows of 2, 3 and 4 cards
const REUSE_MS = 2 * 60 * 1000     // going back to the list within this time shows it as it was

let latest = 0            // number of the newest search; answers to older ones are ignored
let breedsRequest = null

/** A page of best matches in the shape of a search result: each animal carries its match %. */
async function rankedPage(page) {
  const result = await Api.matches.list({ page, size: PAGE_SIZE })
  return { ...result, content: result.content.map(({ animal, score }) => ({ ...animal, matchScore: score })) }
}

export default {
  namespaced: true,

  state: () => ({
    params: null,         // what the current list was searched with, or { rankedFor: userId }
    loadedAt: 0,
    items: [],
    total: 0,
    page: 0,
    totalPages: 0,
    loading: false,       // a new list
    loadingMore: false,   // the next page of the same list
    error: '',
    errorStatus: 0,       // 409: the home profile is not complete
    place: rememberedPlace(),    // { lat, lng } of the user, or null until shared
    breeds: [],           // [{ name, species }]
  }),

  getters: {
    hasMore: (state) => state.page + 1 < state.totalPages,
  },

  mutations: {
    searchStarted(state, params) {
      Object.assign(state, {
        params, loadedAt: 0, items: [], total: 0, page: 0, totalPages: 0,
        loading: true, loadingMore: false, error: '', errorStatus: 0,
      })
    },
    moreStarted(state) {
      state.loadingMore = true
      state.error = ''
    },
    pageLoaded(state, result) {
      // An animal can move to the next page while the user reads; show it once.
      const shown = new Set(state.items.map((animal) => animal.id))
      state.items = [...state.items, ...result.content.filter((animal) => !shown.has(animal.id))]
      state.total = result.totalElements
      state.page = result.page
      state.totalPages = result.totalPages
      state.loadedAt = Date.now()
      state.loading = false
      state.loadingMore = false
    },
    failed(state, { message, status }) {
      state.error = message
      state.errorStatus = status
      state.loading = false
      state.loadingMore = false
    },
    /** The next visit to the list loads it again. */
    outdated(state) {
      state.loadedAt = 0
    },
    setPlace(state, place) {
      state.place = place
    },
    setBreeds(state, breeds) {
      state.breeds = breeds
    },
  },

  actions: {
    async search({ commit, state, dispatch }, { params, force = false }) {
      const same = JSON.stringify(params) === JSON.stringify(state.params)
      const fresh = state.loading || Date.now() - state.loadedAt < REUSE_MS
      if (same && fresh && !force) return
      commit('searchStarted', params)
      await dispatch('loadPage', 0)
    },

    async loadMore({ commit, state, getters, dispatch }) {
      if (!getters.hasMore || state.loading || state.loadingMore) return
      commit('moreStarted')
      await dispatch('loadPage', state.page + 1)
    },

    async loadPage({ commit, state }, page) {
      const request = ++latest
      try {
        const result = state.params.rankedFor
          ? await rankedPage(page)
          : await Api.animals.search({ ...state.params, page, size: PAGE_SIZE })
        if (request === latest) commit('pageLoaded', result)
      } catch (error) {
        if (request === latest) commit('failed', error)
      }
    },

    async locate({ commit, state }) {
      if (!state.place) commit('setPlace', await currentPlace())
    },

    /** The breed list never changes while the app is open, so it is loaded once. */
    loadBreeds({ commit }) {
      breedsRequest ??= Api.breeds.list()
        .then((breeds) => commit('setBreeds', breeds))
        .catch(() => {
          breedsRequest = null
        })
      return breedsRequest
    },
  },
}
