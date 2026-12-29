import { createStore } from 'vuex'
import animals from './modules/animals'
import applications from './modules/applications'
import auth from './modules/auth'
import favorites from './modules/favorites'
import profile from './modules/profile'
import recommendations from './modules/recommendations'

export default createStore({
  strict: import.meta.env.DEV,
  modules: { animals, applications, auth, favorites, profile, recommendations },
})
