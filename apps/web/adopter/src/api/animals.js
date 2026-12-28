import http from '@/shared/utils/http'

export default {
  search: (params) => http.get('/animals', { params }),
}
