import { createStore } from 'vuex'
import animals from './modules/animals'
import auth from './modules/auth'
import favorites from './modules/favorites'
import profile from './modules/profile'
import recommendations from './modules/recommendations'

export default createStore({
  strict: import.meta.env.DEV,
  modules: { animals, auth, favorites, profile, recommendations },
})
