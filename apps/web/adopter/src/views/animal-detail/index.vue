<script setup>
import { computed, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import Api from '@/api'
import AnimalRow from '@/shared/components/animal/AnimalRow.vue'
import SaveButton from '@/shared/components/animal/SaveButton.vue'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import { ADOPTABLE, ANIMAL_STATUS, SEXES, SIZES, SPECIES } from '@/shared/utils/constants'
import { formatAge } from '@/shared/utils/formatters'
import AlsoLikedRow from './components/AlsoLikedRow.vue'
import AnimalInfoTabs from './components/AnimalInfoTabs.vue'
import MatchBreakdown from './components/MatchBreakdown.vue'
import PhotoGallery from './components/PhotoGallery.vue'

defineOptions({ name: 'AnimalDetailView' })

const STATUS_NOTES = {
  RESERVED: 'is reserved while the shelter reviews an application. You can still apply.',
  ADOPTED: 'has already been adopted.',
  CLOSED: 'is no longer available.',
}

const props = defineProps({
  id: { type: String, required: true },
})
const store = useStore()

const animal = ref(null)
const error = ref(null)

// Back to the list with the filters the user had, when they came from there.
const cameFrom = window.history.state?.back ?? ''
const listLink = /^\/($|\?)/.test(cameFrom) ? cameFrom : '/'

const facts = computed(() => {
  const { breed, ageMonths, size, sex } = animal.value
  return [breed, formatAge(ageMonths), SIZES[size], sex === 'UNKNOWN' ? null : SEXES[sex]].filter(Boolean).join(' · ')
})
const shelter = computed(() => [animal.value.shelterName, animal.value.shelterCity].filter(Boolean).join(' · '))

async function load() {
  const wanted = props.id
  if (animal.value?.id !== wanted) animal.value = null
  error.value = null
  try {
    const result = await Api.animals.get(wanted)
    if (wanted !== props.id) return    // the user has already opened another animal
    animal.value = result
    document.title = `${result.name} · Adopet`
  } catch (e) {
    if (wanted === props.id) error.value = e
  }
}

const pending = computed(() => store.getters['applications/isPending'](props.id))

function loadApplications() {
  // Only decides which button is shown, so an error needs no message.
  if (store.getters['auth/isSignedIn']) store.dispatch('applications/loadOnce').catch(() => {})
}

// The match belongs to the signed-in user, so a change of user loads the page again.
watch([() => props.id, () => store.state.auth.user?.id], () => {
  load()
  loadApplications()
}, { immediate: true })
</script>

<template>
  <div class="page">
    <EmptyState v-if="error?.status === 404" title="We can't find this animal." heading="h1">
      <p>It may have been removed by its shelter.</p>
      <BaseButton to="/">Browse the animals</BaseButton>
    </EmptyState>

    <EmptyState v-else-if="error" title="This page could not be loaded." heading="h1">
      <p>{{ error.message }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </EmptyState>

    <LoadingSpinner v-else-if="!animal" />

    <template v-else>
      <p class="crumbs smallcaps"><RouterLink :to="listLink">Animals</RouterLink> / {{ animal.name }}</p>

      <div class="profile">
        <PhotoGallery :key="animal.id" :photos="animal.photoUrls ?? []" :name="animal.name" />

        <section class="panel" aria-labelledby="animal-name">
          <p class="status smallcaps">{{ ANIMAL_STATUS[animal.status] }} · {{ SPECIES[animal.species] }}</p>
          <h1 id="animal-name">{{ animal.name }}</h1>
          <p class="facts smallcaps">{{ facts }}</p>
          <p class="shelter">{{ shelter }}</p>
          <p v-if="STATUS_NOTES[animal.status]" class="note">{{ animal.name }} {{ STATUS_NOTES[animal.status] }}</p>
          <MatchBreakdown :match="animal.match" :name="animal.name" />
          <div class="row-actions">
            <BaseButton v-if="pending" to="/applications">See your application</BaseButton>
            <BaseButton v-else-if="ADOPTABLE.includes(animal.status)" :to="{ name: 'apply', params: { id: animal.id } }">Apply to adopt</BaseButton>
            <SaveButton :id="animal.id" :key="animal.id" :name="animal.name" with-text />
          </div>
        </section>
      </div>

      <AnimalInfoTabs :key="animal.id" :animal="animal" />
      <AnimalRow v-if="animal.similar?.length" title="Similar animals" :animals="animal.similar" />
      <AlsoLikedRow v-if="store.getters['auth/isSignedIn']" :without="animal.id" />
    </template>
  </div>
</template>

<style scoped>
.crumbs { margin: 0; }
.crumbs a { text-decoration: none; }
.profile { display: grid; grid-template-columns: minmax(0, 1.15fr) minmax(19rem, .85fr); gap: 2rem; align-items: start; margin-top: .6rem; }
.panel { position: sticky; top: calc(var(--top) + 1rem); background: var(--card); border: 1px solid var(--line); border-radius: var(--r); padding: 1.5rem; box-shadow: var(--shadow); }
.panel h1 { font-size: clamp(2.4rem, 5vw, 3.8rem); margin: .2rem 0 .5rem; line-height: .95; overflow-wrap: anywhere; }
.status, .facts, .shelter { margin: 0; }
.shelter { margin-top: .4rem; }
.note { margin: 1rem 0 0; padding: .75rem .9rem; border: 1px solid var(--line); border-radius: var(--r-sm); background: var(--paper); font-size: .9rem; }

@media (max-width: 959px) {
  .profile { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 1.25rem; }
  .panel { position: static; }
}
@media (max-width: 720px) {
  .profile { grid-template-columns: minmax(0, 1fr); }
  .profile > :first-child { width: 100%; max-width: 440px; margin: 0 auto; }
}
</style>
