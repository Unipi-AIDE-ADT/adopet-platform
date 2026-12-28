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

// The API's access token lasts 15 minutes. It is renewed a little earlier.
const RENEW_AFTER_MS = 14 * 60 * 1000

let renewedAt = 0          // when the token was last issued; 0 for a guest
let renewing = null        // the renewal in progress, shared by requests sent at the same time
let onExpired = () => {}

export function sessionStarted() {
  renewedAt = Date.now()
}

export function sessionEnded() {
  renewedAt = 0
}

/** Registers what to do when the API no longer accepts the sign-in. */
export function onSessionExpired(handler) {
  onExpired = handler
}

function renew(http) {
  renewing ??= http.post('/auth/refresh')
    .then(() => {
      if (renewedAt) sessionStarted()
    })
    .finally(() => {
      renewing = null
    })
  return renewing
}

export function addInterceptors(http) {
  http.interceptors.request.use(async (config) => {
    const due = renewedAt && Date.now() - renewedAt > RENEW_AFTER_MS
    if (due && !config.url.startsWith('/auth/')) {
      // After a 401 the user is a guest, and the request goes on as a guest's request.
      await renew(http).catch((error) => {
        if (error.status !== 401) throw error
      })
    }
    return config
  })

  http.interceptors.response.use(
    (response) => response.data,
    (error) => {
      if (axios.isCancel(error)) throw error
      const apiError = error instanceof ApiError ? error : toApiError(error)
      if (apiError.status === 401 && renewedAt) {
        sessionEnded()
        onExpired()
      }
      throw apiError
    },
  )
}
