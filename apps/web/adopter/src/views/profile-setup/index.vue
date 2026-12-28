<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { safeRedirect } from '@/router/guards'
import BaseButton from '@/shared/components/BaseButton.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import StepWizard from '@/shared/components/StepWizard.vue'
import SplitPage from '@/shared/layout/SplitPage.vue'
import { toForm, toRequest } from '@/shared/utils/profile'
import ProfileExperienceStep from './components/ProfileExperienceStep.vue'
import ProfileHomeStep from './components/ProfileHomeStep.vue'
import ProfileHouseholdStep from './components/ProfileHouseholdStep.vue'
import ProfileOutdoorStep from './components/ProfileOutdoorStep.vue'
import ProfilePetsStep from './components/ProfilePetsStep.vue'
import ProfilePreferencesStep from './components/ProfilePreferencesStep.vue'

defineOptions({ name: 'ProfileSetupView' })

const STEPS = [
  { title: 'Where would they live?', component: ProfileHomeStep },
  { title: 'Is there space outside?', component: ProfileOutdoorStep },
  { title: 'Who is at home, and when?', component: ProfileHouseholdStep },
  { title: 'Do you have other pets?', component: ProfilePetsStep },
  { title: 'How much experience do you have?', component: ProfileExperienceStep },
  { title: 'What are you hoping for?', component: ProfilePreferencesStep },
]
const titles = STEPS.map((step) => step.title)

const route = useRoute()
const router = useRouter()
const store = useStore()

const form = ref(null)
const loadError = ref('')
const sending = ref(false)
const error = ref('')

// The step is part of the address, so the browser's back button goes one step back.
// A step can be opened only after the ones before it.
const reached = ref(1)
const step = computed(() => {
  const wanted = Number(route.query.step ?? 1)
  return Number.isInteger(wanted) ? Math.min(Math.max(wanted, 1), reached.value) : 1
})
const afterwards = computed(() => safeRedirect(route.query.redirect))

async function load() {
  loadError.value = ''
  try {
    await store.dispatch('profile/load')
    form.value = toForm(store.state.profile.value)
  } catch (e) {
    loadError.value = e.message
  }
}
onMounted(load)

function open(number) {
  error.value = ''
  reached.value = Math.max(reached.value, number)
  router.push({ query: { ...route.query, step: number } })
}

async function next() {
  if (step.value < STEPS.length) {
    open(step.value + 1)
    return
  }
  const profile = toRequest(form.value)
  const { minAgeMonths, maxAgeMonths } = profile.preferences
  if (minAgeMonths !== null && maxAgeMonths !== null && minAgeMonths > maxAgeMonths) {
    error.value = 'The youngest age is above the oldest age.'
    return
  }
  sending.value = true
  error.value = ''
  try {
    await store.dispatch('profile/save', profile)
    router.replace(afterwards.value)
  } catch (e) {
    error.value = Object.values(e.fields ?? {})[0] ?? e.message
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <SplitPage>
    <div v-if="loadError">
      <h1>Your home</h1>
      <p class="form-error" role="alert">{{ loadError }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </div>
    <LoadingSpinner v-else-if="!form" />
    <StepWizard
      v-else
      :titles="titles"
      :step="step"
      finish-label="Save my profile"
      :sending="sending"
      :error="error"
      @back="open(step - 1)"
      @next="next"
    >
      <p v-if="step === 1" class="muted">Six short steps, about a minute. We compare your answers with what each animal needs.</p>
      <component :is="STEPS[step - 1].component" v-model="form" />
      <template #leave><RouterLink :to="afterwards">Skip for now</RouterLink></template>
    </StepWizard>
  </SplitPage>
</template>
