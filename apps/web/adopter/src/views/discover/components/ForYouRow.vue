<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import AnimalRow from '@/shared/components/animal/AnimalRow.vue'
import { formatReasons } from '@/shared/utils/formatters'

const store = useStore()

const animals = computed(() => store.state.recommendations.forYou.map((item) => item.animal))
const notes = computed(() => Object.fromEntries(
  store.state.recommendations.forYou.map((item) => [item.animal.id, formatReasons(item.reasons)]),
))
const text = computed(() => {
  const breeds = store.state.recommendations.adoptedBreeds
  return breeds.length
    ? `Adopters like you often adopted: ${breeds.join(', ')}`
    : 'From the traits you prefer and the animals you saved'
})

onMounted(() => store.dispatch('recommendations/loadForYou'))
</script>

<template>
  <AnimalRow v-if="animals.length" class="for-you" title="For you" :text="text" :animals="animals" :notes="notes" />
</template>

<style scoped>
.for-you { margin: 1.1rem 0 1.4rem; padding: 1rem 1.1rem .1rem; border: 1px solid var(--line); border-radius: var(--r); background: var(--paper-2); }
</style>
