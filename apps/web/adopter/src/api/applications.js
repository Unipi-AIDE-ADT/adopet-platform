import http from '@/shared/utils/http'

export default {
  /** The user's applications, newest first. */
  list: () => http.get('/applications'),
  /** { animalId, message } → { applicationId, hoursAloneWarning } */
  submit: (application) => http.post('/applications', application),
  /** The approved applications, newest decision first. */
  adoptions: () => http.get('/adoptions'),
  withdraw: (id) => http.post(`/applications/${encodeURIComponent(id)}/withdraw`),
}
