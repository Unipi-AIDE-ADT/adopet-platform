import http from '@/shared/utils/http'

export default {
  get: (id) => http.get(`/shelters/${encodeURIComponent(id)}`),
}
