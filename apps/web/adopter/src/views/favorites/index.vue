<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import { formatAnimalCount } from '@/shared/utils/formatters'
import CompareBar from './components/CompareBar.vue'
import SavedAnimal from './components/SavedAnimal.vue'

defineOptions({ name: 'FavoritesView' })

const store = useStore()

const items = computed(() => store.state.favorites.items)
const loading = ref(true)
const error = ref('')
const hasProfile = ref(null)    // null while not known
const title = ref(null)

async function load() {
  loading.value = true
  error.value = ''
  try {
    await store.dispatch('favorites/load')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

/** The API sends no score both for "no home profile" and for "not a match"; the profile tells which. */
async function checkProfile() {
  try {
    await store.dispatch('profile/load')
    hasProfile.value = store.state.profile.complete
  } catch {
    // Without the answer, the page only leaves the hint out.
  }
}

/** The clicked button is gone with its animal, so the keyboard focus needs a new place. */
watch(() => items.value.length, (now, before) => {
  if (now < before) title.value.focus()
}, { flush: 'post' })

onMounted(() => {
  load()
  checkProfile()
})
</script>

<template>
  <div class="page">
    <h1 ref="title" tabindex="-1">Saved animals</h1>

    <EmptyState v-if="error" title="Your saved animals could not be loaded.">
      <p>{{ error }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </EmptyState>
    <LoadingSpinner v-else-if="loading && !items.length" />
    <EmptyState v-else-if="!items.length" title="You have not saved an animal yet.">
      <p>Click the heart on an animal to find it here again.</p>
      <BaseButton to="/">Browse the animals</BaseButton>
    </EmptyState>

    <template v-else>
      <p class="muted" role="status">{{ formatAnimalCount(items.length) }}. Choose two or three to compare them.</p>
      <p v-if="hasProfile === false" class="hint">
        <RouterLink :to="{ name: 'profile-setup', query: { redirect: '/saved' } }">Describe your home</RouterLink>
        to see how well these animals fit.
      </p>
      <ul>
        <SavedAnimal
          v-for="item in items"
          :key="item.animal.id"
          :animal="item.animal"
          :score="item.score"
          :has-profile="hasProfile"
        />
      </ul>
      <CompareBar />
    </template>
  </div>
</template>

<style scoped>
h1 { margin: 0 0 .4rem; }
h1:focus { outline: none; }
.muted { margin: 0; }
.hint { margin: 1rem 0 0; padding: .75rem 1rem; border: 1px solid #b9cfee; border-radius: var(--r-sm); background: var(--accent-soft); }
ul { display: grid; gap: .9rem; margin: 1.3rem 0 5rem; padding: 0; list-style: none; }
</style>
