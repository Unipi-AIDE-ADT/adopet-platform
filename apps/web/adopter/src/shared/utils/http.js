import axios from 'axios'
import { addInterceptors } from './interceptors'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 15000,
  withCredentials: true,
  // Lists are sent as traits=CALM&traits=PLAYFUL, the form Spring reads.
  paramsSerializer: { indexes: null },
})

addInterceptors(http)

export default http
