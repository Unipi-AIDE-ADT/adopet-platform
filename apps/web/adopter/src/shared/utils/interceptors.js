import axios from 'axios'

const MESSAGES = {
  401: 'Please sign in to continue.',
  403: 'You are not allowed to do this.',
  404: 'We could not find what you asked for.',
  429: 'Too many attempts. Please wait and try again.',
}

/** The one kind of error that views and store actions receive from the API layer. */
export class ApiError extends Error {
  constructor(message, status = 0, fields = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status    // HTTP status, or 0 when the server did not answer
    this.fields = fields    // one message per invalid form field
  }
}

function toApiError(error) {
  if (!error.response) {
    return new ApiError('Adopet cannot be reached. Check your connection and try again.')
  }
  const { status, data } = error.response
  const message = status < 500 && data?.detail
    ? data.detail
    : MESSAGES[status] ?? 'Something went wrong on our side. Please try again.'
  return new ApiError(message, status, data?.errors)
}

export function addInterceptors(http) {
  http.interceptors.response.use(
    (response) => response.data,
    (error) => Promise.reject(axios.isCancel(error) ? error : toApiError(error)),
  )
}
