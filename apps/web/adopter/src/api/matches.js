import http from '@/shared/utils/http'

export default {
  /** Every adoptable animal with its match %, best first. Not more than 50 per page. */
  list: (params) => http.get('/matches', { params }),
}
