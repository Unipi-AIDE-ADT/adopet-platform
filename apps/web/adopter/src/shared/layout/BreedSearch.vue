<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { SPECIES } from '@/shared/utils/constants'

const router = useRouter()
const store = useStore()

const text = ref('')
const input = ref(null)

// "Mixed Breed" exists for dogs and for cats, so the species is part of each suggestion.
const options = computed(() => store.state.animals.breeds.map((breed) => ({
  ...breed,
  label: `${breed.name} (${SPECIES[breed.species]})`,
})))

function open(breed) {
  text.value = ''
  router.push({ path: '/', query: { species: breed.species, breed: breed.name } })
}

/** Choosing a suggestion fills in its whole label: search at once. */
function typed() {
  input.value.setCustomValidity('')
  const chosen = options.value.find((option) => option.label === text.value)
  if (chosen) open(chosen)
}

async function submit() {
  const wanted = text.value.trim().toLowerCase()
  if (!wanted) return
  await store.dispatch('animals/loadBreeds')
  const found = options.value.find((option) => option.name.toLowerCase() === wanted)
    ?? options.value.find((option) => option.label.toLowerCase().includes(wanted))
  if (found) {
    open(found)
  } else {
    input.value.setCustomValidity('We have no breed with this name.')
    input.value.reportValidity()
  }
}
</script>

<template>
  <form class="search" role="search" novalidate @submit.prevent="submit">
    <svg class="ico" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.75">
      <circle cx="11" cy="11" r="6" />
      <path d="M16 16l5 5" stroke-linecap="round" />
    </svg>
    <input
      ref="input"
      v-model="text"
      type="search"
      list="breed-options"
      placeholder="Search by breed"
      aria-label="Search by breed"
      autocomplete="off"
      @focus="store.dispatch('animals/loadBreeds')"
      @input="typed"
    >
    <datalist id="breed-options">
      <option v-for="option in options" :key="option.label" :value="option.label" />
    </datalist>
  </form>
</template>
