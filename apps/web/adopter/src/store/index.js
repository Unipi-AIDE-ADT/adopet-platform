import { createStore } from 'vuex'
import animals from './modules/animals'
import auth from './modules/auth'
import profile from './modules/profile'

export default createStore({
  strict: import.meta.env.DEV,
  modules: { animals, auth, profile },
})
