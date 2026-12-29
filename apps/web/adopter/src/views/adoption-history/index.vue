<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import Api from '@/api'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import { SPECIES } from '@/shared/utils/constants'
import { formatDate } from '@/shared/utils/formatters'

defineOptions({ name: 'AdoptionHistoryView' })

const adoptions = ref(null)
const error = ref('')

const kind = ({ species, breed }) => [SPECIES[species], breed].filter(Boolean).join(' · ')
const place = ({ name, city }) => [name, city].filter(Boolean).join(', ')

async function load() {
  error.value = ''
  try {
    adoptions.value = await Api.applications.adoptions()
  } catch (e) {
    error.value = e.message
  }
}
onMounted(load)
</script>

<template>
  <div class="page">
    <p class="crumbs smallcaps"><RouterLink to="/profile">Profile</RouterLink> / Adoption history</p>
    <h1>Adoption history</h1>

    <EmptyState v-if="error" title="Your adoptions could not be loaded.">
      <p>{{ error }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </EmptyState>
    <LoadingSpinner v-else-if="!adoptions" />
    <EmptyState v-else-if="!adoptions.length" title="You have not adopted yet.">
      <p>When a shelter approves an application, the animal appears here.</p>
      <BaseButton to="/applications">My applications</BaseButton>
    </EmptyState>

    <ul v-else>
      <li v-for="{ id, animal, shelter, decidedAt } in adoptions" :key="id">
        <AnimalPhoto :src="animal.photoUrl" ratio="1 / 1" />
        <div>
          <p class="smallcaps">{{ kind(animal) }}</p>
          <h2><RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink></h2>
          <p>Adopted on {{ formatDate(decidedAt) }} from {{ place(shelter) }}</p>
        </div>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.crumbs { margin: 0; }
.crumbs a { text-decoration: none; }
ul { display: grid; gap: .9rem; margin: 0; padding: 0; list-style: none; }
li { display: grid; grid-template-columns: 96px minmax(0, 1fr); gap: 1.1rem; align-items: center; padding: .8rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
li p { margin: 0; }
h2 { margin: .15rem 0 .25rem; font-size: 1.6rem; line-height: 1.05; overflow-wrap: anywhere; }
h2 a { color: inherit; text-decoration: none; }
h2 a:hover { color: var(--accent); }
</style>
