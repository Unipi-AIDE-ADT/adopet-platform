<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import Api from '@/api'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import StepWizard from '@/shared/components/StepWizard.vue'
import { ADOPTABLE, VISIT_TIMES } from '@/shared/utils/constants'
import { toForm, toRequest } from '@/shared/utils/profile'
import { useSteps } from '@/shared/composables/useSteps'
import ApplicationAnimal from './components/ApplicationAnimal.vue'
import ApplicationExperienceStep from './components/ApplicationExperienceStep.vue'
import ApplicationHomeCheckStep from './components/ApplicationHomeCheckStep.vue'
import ApplicationMeetGreetStep from './components/ApplicationMeetGreetStep.vue'
import ApplicationReviewStep from './components/ApplicationReviewStep.vue'

defineOptions({ name: 'ApplyView' })

const TITLES = ['Your home', 'Your experience', 'Meet and greet', 'Review and send']

const props = defineProps({
  id: { type: String, required: true },
})
const store = useStore()
const { step, open } = useSteps()

const animal = ref(null)
const profile = ref(null)                          // the form of steps 1 and 2
const visit = reactive({ times: [], note: '' })    // the form of step 3
const loadError = ref(null)

const sending = ref(false)
const error = ref('')
const result = ref(null)    // the API's answer, once the application is sent

const adoptable = computed(() => ADOPTABLE.includes(animal.value.status))

async function load() {
  loadError.value = null
  try {
    const [loaded] = await Promise.all([Api.animals.get(props.id), store.dispatch('profile/load')])
    animal.value = loaded
    profile.value = toForm(store.state.profile.value)
  } catch (e) {
    loadError.value = e
  }
}
onMounted(load)

function go(number) {
  error.value = ''
  open(number)
}

/** The API stores one text, so the visiting times become its first line. */
function message() {
  const times = visit.times.map((time) => VISIT_TIMES[time]).join(', ')
  return [times && `Can visit: ${times}.`, visit.note].filter(Boolean).join('\n\n')
}

/** The application copies the saved home profile, so changes must be saved before it is sent. */
async function saveProfile() {
  const edited = toRequest(profile.value)
  const saved = toRequest(toForm(store.state.profile.value))
  if (!store.state.profile.complete || JSON.stringify(edited) !== JSON.stringify(saved)) {
    await store.dispatch('profile/save', edited)
  }
}

async function next() {
  if (step.value < TITLES.length) {
    go(step.value + 1)
    return
  }
  sending.value = true
  error.value = ''
  try {
    await saveProfile()
    result.value = await Api.applications.submit({ animalId: props.id, message: message() })
    store.commit('animals/outdated')    // the animal is reserved now
    window.scrollTo({ top: 0, behavior: 'instant' })
  } catch (e) {
    error.value = Object.values(e.fields ?? {})[0] ?? e.message
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <div class="page">
    <EmptyState v-if="loadError" :title="loadError.status === 404 ? 'We can\'t find this animal.' : 'This page could not be loaded.'" heading="h1">
      <p>{{ loadError.status === 404 ? 'It may have been removed by its shelter.' : loadError.message }}</p>
      <BaseButton v-if="loadError.status === 404" to="/">Browse the animals</BaseButton>
      <BaseButton v-else @click="load">Try again</BaseButton>
    </EmptyState>

    <LoadingSpinner v-else-if="!profile" />

    <EmptyState v-else-if="result" :title="`Your application for ${animal.name} is sent.`" heading="h1" role="status">
      <p>{{ animal.shelterName }} will look at it and decide. {{ animal.name }} is reserved in the meantime.</p>
      <p v-if="result.hoursAloneWarning">
        You are away longer than {{ animal.name }} should be alone. The shelter may ask you about this.
      </p>
      <BaseButton to="/">Back to the animals</BaseButton>
    </EmptyState>

    <EmptyState v-else-if="!adoptable" :title="`${animal.name} is no longer available.`" heading="h1">
      <p>Other animals are still looking for a home.</p>
      <BaseButton to="/">Browse the animals</BaseButton>
    </EmptyState>

    <template v-else>
      <p class="crumbs smallcaps"><RouterLink :to="`/animals/${id}`">{{ animal.name }}</RouterLink> / Adoption application</p>
      <div class="columns">
        <StepWizard
          class="form"
          :titles="TITLES"
          :step="step"
          finish-label="Send application"
          :sending="sending"
          :error="error"
          @back="go(step - 1)"
          @next="next"
        >
          <ApplicationHomeCheckStep v-if="step === 1" v-model:profile="profile" :animal="animal" />
          <ApplicationExperienceStep v-else-if="step === 2" v-model:profile="profile" :animal="animal" />
          <ApplicationMeetGreetStep v-else-if="step === 3" v-model:visit="visit" :animal="animal" />
          <ApplicationReviewStep v-else :animal="animal" :profile="profile" :visit="visit" @edit="go" />
          <template #leave><RouterLink :to="`/animals/${id}`">Cancel</RouterLink></template>
        </StepWizard>
        <ApplicationAnimal :animal="animal" />
      </div>
    </template>
  </div>
</template>

<style scoped>
.crumbs { margin: 0 0 1rem; }
.crumbs a { text-decoration: none; }
.columns { display: grid; grid-template-columns: minmax(0, 1fr) 320px; gap: 1.75rem; align-items: start; }
.form { padding: 1.6rem 1.8rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.form :deep(h1) { margin: .3rem 0 .6rem; font-size: clamp(1.9rem, 4vw, 2.6rem); }

@media (max-width: 959px) {
  .columns { grid-template-columns: minmax(0, 1fr); }
}
@media (max-width: 720px) {
  .form { padding: 1.2rem 1.1rem; }
}
</style>
