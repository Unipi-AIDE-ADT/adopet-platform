<script setup>
import { computed, onMounted, ref } from 'vue'
import { onBeforeRouteLeave, RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import ChoicePills from '@/shared/components/form/ChoicePills.vue'
import ExperienceField from '@/shared/components/form/ExperienceField.vue'
import HomeFields from '@/shared/components/form/HomeFields.vue'
import HoursField from '@/shared/components/form/HoursField.vue'
import PreferenceFields from '@/shared/components/form/PreferenceFields.vue'
import SwitchField from '@/shared/components/form/SwitchField.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import { SPECIES } from '@/shared/utils/constants'
import { profileProblem, toForm, toRequest } from '@/shared/utils/profile'

defineOptions({ name: 'ProfileView' })

const store = useStore()

const user = computed(() => store.state.auth.user)
const form = ref(null)
const savedForm = ref('')    // the form as text when it was last loaded or saved
const loadError = ref('')
const sending = ref(false)
const error = ref('')
const saved = ref(false)

const changed = computed(() => form.value !== null && JSON.stringify(toRequest(form.value)) !== savedForm.value)

function fill() {
  form.value = toForm(store.state.profile.value)
  savedForm.value = JSON.stringify(toRequest(form.value))
}

async function load() {
  loadError.value = ''
  try {
    await store.dispatch('profile/load')
    fill()
  } catch (e) {
    loadError.value = e.message
  }
}
onMounted(load)

async function save() {
  saved.value = false
  error.value = profileProblem(form.value)
  if (error.value) return
  sending.value = true
  try {
    await store.dispatch('profile/save', toRequest(form.value))
    fill()
    saved.value = true
  } catch (e) {
    error.value = Object.values(e.fields ?? {})[0] ?? e.message
  } finally {
    sending.value = false
  }
}

onBeforeRouteLeave(() => {
  // After signing out or when the session has ended, there is nothing left to save.
  if (!user.value || !changed.value) return true
  return window.confirm('Leave without saving your changes?')
})
</script>

<template>
  <div class="page">
    <EmptyState v-if="loadError" title="Your profile could not be loaded." heading="h1">
      <p>{{ loadError }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </EmptyState>
    <LoadingSpinner v-else-if="!form || !user" />

    <template v-else>
      <h1>{{ user.name }}</h1>
      <p class="muted email">{{ user.email }}</p>

      <div class="columns">
        <form class="card" @submit.prevent="save">
          <section class="form-sec">
            <h2>Home</h2>
            <HomeFields v-model="form" />
            <div class="garden"><SwitchField v-model="form.housing.hasGarden" label="Garden" hint="A private outdoor space" /></div>
          </section>
          <section class="form-sec">
            <h2>Household</h2>
            <SwitchField v-model="form.household.hasChildren" label="Children live here" />
            <ChoicePills v-model="form.household.otherPets" class="pets" legend="Other pets at home" :options="SPECIES" />
          </section>
          <section class="form-sec">
            <h2>Experience and routine</h2>
            <ExperienceField v-model="form.experience" />
            <div class="hours"><HoursField v-model="form.hoursAwayDaily" /></div>
          </section>
          <section class="form-sec">
            <h2>What you are looking for</h2>
            <PreferenceFields v-model="form.preferences" />
          </section>

          <p class="form-error" role="alert">{{ error }}</p>
          <div class="foot">
            <BaseButton type="submit" :loading="sending">Save my profile</BaseButton>
            <span role="status">
              <template v-if="changed">You have unsaved changes.</template>
              <template v-else-if="saved">Saved. Match percentages now use it.</template>
            </span>
          </div>
        </form>

        <aside class="card">
          <h2>More</h2>
          <ul>
            <li><RouterLink to="/adoptions">Adoption history</RouterLink></li>
            <li><RouterLink to="/applications">My applications</RouterLink></li>
            <li><RouterLink :to="{ name: 'profile-setup', query: { redirect: '/profile' } }">Go through the six steps again</RouterLink></li>
          </ul>
          <p class="muted">Your home, your household and your hours away decide every match percentage you see. Applications you have already sent keep the details from that day.</p>
        </aside>
      </div>
    </template>
  </div>
</template>

<style scoped>
h1 { margin-bottom: .2rem; overflow-wrap: anywhere; }
.email { margin: 0 0 1.4rem; overflow-wrap: anywhere; }
.columns { display: grid; grid-template-columns: minmax(0, 1fr) 300px; gap: 1.75rem; align-items: start; }
.card { padding: 1.6rem 1.8rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.garden { margin-top: .6rem; }
.pets { margin-top: 1.1rem; }
.hours { margin-top: 1.4rem; }
.foot { display: flex; flex-wrap: wrap; gap: .8rem 1rem; align-items: center; }
.foot span { color: var(--muted); font-size: .92rem; }
aside { position: sticky; top: calc(var(--top) + 1rem); }
aside h2 { margin: 0 0 .6rem; font-size: 1.3rem; }
aside ul { display: grid; gap: .5rem; margin: 0 0 1rem; padding: 0; list-style: none; }
aside p { margin: 0; font-size: .88rem; }

@media (max-width: 959px) {
  .columns { grid-template-columns: minmax(0, 1fr); }
  aside { position: static; }
}
@media (max-width: 720px) {
  .card { padding: 1.2rem 1.1rem; }
}
</style>
