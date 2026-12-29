import http from '@/shared/utils/http'

export default {
  /** [{ animal, score }], last saved first. */
  list: () => http.get('/favorites'),
  save: (animalId) => http.put(`/favorites/${encodeURIComponent(animalId)}`),
  unsave: (animalId) => http.delete(`/favorites/${encodeURIComponent(animalId)}`),
  /** Two or three saved animals. */
  compare: (ids) => http.get('/favorites/compare', { params: { ids } }),
}
