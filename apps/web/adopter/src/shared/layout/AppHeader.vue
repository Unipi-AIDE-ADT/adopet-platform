<script setup>
import { computed, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import BreedSearch from './BreedSearch.vue'

const route = useRoute()
const store = useStore()

const user = computed(() => store.state.auth.user)
const firstName = computed(() => user.value?.name.split(' ')[0])
const savedCount = computed(() => store.state.favorites.ids.length)
const signInLink = computed(() => ({
  name: 'sign-in',
  query: route.path === '/' ? {} : { redirect: route.fullPath },
}))

const signingOut = ref(false)
const signOutError = ref('')

async function signOut() {
  signingOut.value = true
  signOutError.value = ''
  try {
    await store.dispatch('auth/signOut')
    // Loads the app again, so nothing of this user stays in memory.
    window.location.assign('/')
  } catch (error) {
    signOutError.value = error.message
    signingOut.value = false
  }
}
</script>

<template>
  <header class="topbar" :class="{ 'signed-in': user }">
    <RouterLink class="logo" to="/">
      <svg viewBox="0 0 22 28" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.75">
        <rect x="3" y="2" width="16" height="24" rx="3" />
        <circle cx="11" cy="8" r="1.6" />
      </svg>
      Adopet
    </RouterLink>

    <BreedSearch />

    <nav class="nav" aria-label="Account">
      <RouterLink v-if="!user" :to="signInLink">Sign in</RouterLink>
      <template v-else>
        <span v-if="signOutError" class="field-error" role="alert">{{ signOutError }}</span>
        <RouterLink to="/saved">Saved <span v-if="savedCount" class="badge">{{ savedCount }}</span></RouterLink>
        <RouterLink to="/applications">Applications</RouterLink>
        <RouterLink to="/profile" :aria-label="`${firstName}, your profile`"><span class="name">{{ firstName }}</span></RouterLink>
        <button type="button" class="texty" :disabled="signingOut" @click="signOut">Sign out</button>
      </template>
    </nav>
  </header>
</template>

<style scoped>
.name { max-width: 9rem; overflow: hidden; text-overflow: ellipsis; }

/* On a phone or tablet, the links of a signed-in user need a row of their own. */
@media (max-width: 959px) {
  .signed-in { grid-template-columns: auto 1fr; gap: .5rem 1rem; }
  .signed-in .search { grid-column: auto; order: 0; }
  .signed-in .nav { grid-column: 1 / -1; justify-content: space-between; margin: 0 -.5rem; }
}
@media (max-width: 720px) {
  .name { max-width: 4.5rem; }
}
@media (max-width: 374px) {
  .signed-in .nav > * { padding: .4rem .3rem; font-size: .82rem; }
  .name { max-width: 3.5rem; }
}
</style>
