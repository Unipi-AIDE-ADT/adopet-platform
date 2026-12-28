import http from '@/shared/utils/http'

export default {
  list: () => http.get('/breeds'),
}
