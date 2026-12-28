import http from '@/shared/utils/http'

export default {
  register: (account) => http.post('/auth/register', account),
  login: (email, password) => http.post('/auth/login', { email, password }),
  refresh: () => http.post('/auth/refresh'),
  logout: () => http.post('/auth/logout'),
}
