import http from '@/shared/utils/http'

export default {
  get: () => http.get('/profile'),
  save: (profile) => http.put('/profile', profile),
}
