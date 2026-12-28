<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { ANIMAL_STATUS, SIZES, TRAITS } from '@/shared/utils/constants'
import { formatAge, formatDistance } from '@/shared/utils/formatters'
import AnimalPhoto from './AnimalPhoto.vue'

const props = defineProps({
  animal: { type: Object, required: true },
  wide: Boolean,
})

const facts = computed(() => [props.animal.breed, formatAge(props.animal.ageMonths), SIZES[props.animal.size]]
  .filter(Boolean).join(' · '))

const place = computed(() => {
  const { shelterName, distanceKm, shelterCity } = props.animal
  return [shelterName, distanceKm == null ? shelterCity : formatDistance(distanceKm)].filter(Boolean).join(' · ')
})
</script>

<template>
  <article class="card" :class="{ wide }">
    <div class="media">
      <AnimalPhoto :src="animal.photoUrl" />
      <span class="ribbon" :class="animal.status.toLowerCase()">{{ ANIMAL_STATUS[animal.status] }}</span>
    </div>
    <div class="body">
      <h3><RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink></h3>
      <p class="facts smallcaps">{{ facts }}</p>
      <p class="where">{{ place }}</p>
      <ul v-if="animal.traits?.length" class="traits">
        <li v-for="trait in animal.traits.slice(0, 3)" :key="trait">{{ TRAITS[trait] }}</li>
      </ul>
    </div>
  </article>
</template>

<style scoped>
.card { position: relative; min-width: 0; display: flex; flex-direction: column; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); transition: box-shadow .2s, transform .2s, border-color .2s; }
.card:hover { box-shadow: var(--shadow); border-color: #c8d6e8; transform: translateY(-2px); }
.media { position: relative; padding: .5rem .5rem 0; }
.ribbon { position: absolute; top: 1.1rem; left: 1.1rem; background: rgba(255, 255, 255, .95); color: var(--ok); font-size: .7rem; letter-spacing: .08em; text-transform: uppercase; font-weight: 700; padding: .28rem .6rem; border-radius: 999px; display: inline-flex; align-items: center; gap: .35rem; }
.ribbon::before { content: ""; width: .45rem; height: .45rem; border-radius: 50%; background: currentColor; }
.ribbon.reserved { color: var(--warn); }
.ribbon.adopted, .ribbon.closed { color: var(--muted); }
.body { padding: 1rem; display: flex; flex-direction: column; gap: .3rem; flex: 1; min-width: 0; }
h3 { margin: 0; font-size: 1.65rem; line-height: 1; overflow-wrap: anywhere; }
h3 a { color: var(--ink); text-decoration: none; }
h3 a::after { content: ""; position: absolute; inset: 0; border-radius: var(--r); }
h3 a:focus-visible { outline: none; }
h3 a:focus-visible::after { outline: 2px solid var(--focus); outline-offset: 3px; }
.card:hover h3 a { color: var(--accent); }
.facts, .where { margin: 0; }
.where { font-size: .9rem; color: var(--muted); }
.traits { display: flex; flex-wrap: wrap; gap: .35rem; list-style: none; margin: .45rem 0 0; padding: 0; }
.traits li { background: var(--paper); border: 1px solid var(--line); padding: .12rem .55rem; border-radius: 6px; font-size: .76rem; font-weight: 500; }

.wide { display: grid; grid-template-columns: 180px minmax(0, 1fr); }
.wide .media { padding: .5rem; }
.wide .body { padding: 1rem 1.2rem; }
@media (max-width: 959px) { .wide { grid-template-columns: 130px minmax(0, 1fr); } }
</style>
