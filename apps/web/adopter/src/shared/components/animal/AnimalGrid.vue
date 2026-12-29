<script setup>
import AnimalCard from './AnimalCard.vue'

defineProps({
  animals: { type: Array, required: true },
  loading: Boolean,
  layout: { type: String, default: 'grid', validator: (v) => ['grid', 'list'].includes(v) },
})
</script>

<template>
  <div class="cards" :class="layout" :aria-busy="loading">
    <template v-if="loading">
      <div v-for="n in 8" :key="n" class="placeholder" aria-hidden="true">
        <div class="shine photo"></div>
        <div class="shine line"></div>
        <div class="shine line short"></div>
      </div>
    </template>
    <AnimalCard v-for="animal in animals" v-else :key="animal.id" :animal="animal" :wide="layout === 'list'" heading="h2" />
  </div>
</template>

<style scoped>
.cards { display: grid; grid-template-columns: 1fr; gap: 1.25rem; margin-top: 1.1rem; }
@media (min-width: 560px) { .grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (min-width: 768px) { .grid { grid-template-columns: repeat(3, minmax(0, 1fr)); } }
@media (min-width: 1440px) { .grid { grid-template-columns: repeat(4, minmax(0, 1fr)); } }

.placeholder { padding: .5rem .5rem 1.4rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.shine { border-radius: 6px; background: linear-gradient(90deg, #e3ebf5 0%, #f4f7fb 45%, #e3ebf5 100%) 0 0 / 200% 100%; animation: shine 1.1s ease-in-out infinite; }
.photo { aspect-ratio: 4 / 5; border-radius: var(--r-sm); }
.list .photo { aspect-ratio: auto; height: 8rem; }
.line { height: .85rem; margin: .8rem .5rem 0; }
.line.short { width: 55%; }
@keyframes shine { to { background-position: -200% 0; } }
</style>
