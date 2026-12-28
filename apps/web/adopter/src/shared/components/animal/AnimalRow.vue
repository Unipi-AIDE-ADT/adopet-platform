<script setup>
import AnimalCard from './AnimalCard.vue'

defineProps({
  title: { type: String, required: true },
  animals: { type: Array, required: true },
})
</script>

<template>
  <section class="row">
    <h2>{{ title }}</h2>
    <ul>
      <li v-for="animal in animals" :key="animal.id"><AnimalCard :animal="animal" /></li>
    </ul>
  </section>
</template>

<style scoped>
.row { margin-top: 2.2rem; }
h2 { margin: 0; }
ul { display: flex; gap: 1rem; overflow-x: auto; margin: .6rem -.2rem 0; padding: .4rem .2rem 1rem; list-style: none; scroll-snap-type: x proximity; }
li { flex: 0 0 236px; display: grid; scroll-snap-align: start; }
</style>
