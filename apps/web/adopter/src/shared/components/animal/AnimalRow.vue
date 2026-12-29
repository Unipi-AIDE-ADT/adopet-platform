<script setup>
import AnimalCard from './AnimalCard.vue'

defineProps({
  title: { type: String, required: true },
  text: { type: String, default: '' },
  animals: { type: Array, required: true },
  notes: { type: Object, default: () => ({}) },    // { animalId: 'why this animal' }
})
</script>

<template>
  <section class="row">
    <h2>{{ title }}</h2>
    <p v-if="text">{{ text }}</p>
    <ul>
      <li v-for="animal in animals" :key="animal.id"><AnimalCard :animal="animal" :note="notes[animal.id]" /></li>
    </ul>
  </section>
</template>

<style scoped>
.row { margin-top: 2.2rem; }
h2 { margin: 0; }
p { margin: .2rem 0 0; font-size: .9rem; color: var(--muted); }
ul { display: flex; gap: 1rem; overflow-x: auto; margin: .6rem -.2rem 0; padding: .4rem .2rem 1rem; list-style: none; scroll-snap-type: x proximity; }
li { flex: 0 0 236px; display: grid; scroll-snap-align: start; }
</style>
