import http from '@/shared/utils/http'

export default {
  forYou: () => http.get('/recommendations/for-you'),
  alsoLiked: () => http.get('/recommendations/also-liked'),
  adoptersLikeYou: () => http.get('/recommendations/adopters-like-you'),
}
