import http from '@/shared/utils/http'

export default {
  /** { animalId, message } → { applicationId, hoursAloneWarning } */
  submit: (application) => http.post('/applications', application),
}
