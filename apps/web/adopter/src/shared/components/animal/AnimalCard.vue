<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { ANIMAL_STATUS, SIZES, TRAITS } from '@/shared/utils/constants'
import { formatAge, formatDistance } from '@/shared/utils/formatters'
import AnimalPhoto from './AnimalPhoto.vue'
import MatchBadge from './MatchBadge.vue'
import SaveButton from './SaveButton.vue'

const props = defineProps({
  animal: { type: Object, required: true },    // with matchScore when the list knows it
  note: { type: String, default: '' },
  wide: Boolean,
  heading: { type: String, default: 'h3' },    // h2 when the card stands directly below the page title
})

const facts = computed(() => [props.animal.breed, formatAge(props.animal.ageMonths), SIZES[props.animal.size]]
  .filter(Boolean).join(' · '))

const hasMatch = computed(() => props.animal.matchScore != null)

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
      <MatchBadge v-if="hasMatch" class="badge" :score="animal.matchScore" />
    </div>
    <div class="body">
      <component :is="heading" class="name" :class="{ beside: hasMatch }"><RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink></component>
      <p class="facts smallcaps">{{ facts }}</p>
      <p class="where">{{ place }}</p>
      <ul v-if="animal.traits?.length" class="traits">
        <li v-for="trait in animal.traits.slice(0, 3)" :key="trait">{{ TRAITS[trait] }}</li>
      </ul>
      <p v-if="note" class="note">{{ note }}</p>
    </div>
    <SaveButton :id="animal.id" class="heart-place" :name="animal.name" />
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
.badge { position: absolute; right: 1.1rem; bottom: -1.7rem; }
.heart-place { position: absolute; top: 1rem; right: 1rem; z-index: 1; }
.body { padding: 1rem; display: flex; flex-direction: column; gap: .3rem; flex: 1; min-width: 0; }
.name { margin: 0; font-size: 1.65rem; line-height: 1; overflow-wrap: anywhere; }
.beside { padding-right: 3.7rem; }
.name a { color: var(--ink); text-decoration: none; }
.name a::after { content: ""; position: absolute; inset: 0; border-radius: var(--r); }
.name a:focus-visible { outline: none; }
.name a:focus-visible::after { outline: 2px solid var(--focus); outline-offset: 3px; }
.card:hover .name a { color: var(--accent); }
.facts, .where { margin: 0; }
.where { font-size: .9rem; color: var(--muted); }
.traits { display: flex; flex-wrap: wrap; gap: .35rem; list-style: none; margin: .45rem 0 0; padding: 0; }
.traits li { background: var(--paper); border: 1px solid var(--line); padding: .12rem .55rem; border-radius: 6px; font-size: .76rem; font-weight: 500; }
.note { margin: .35rem 0 0; font-size: .8rem; line-height: 1.35; color: var(--accent-2); }

.wide { display: grid; grid-template-columns: 180px minmax(0, 1fr); }
.wide .media { padding: .5rem; }
.wide .badge { right: 1rem; bottom: 1rem; }
.wide .name { padding-right: 3rem; }
.wide .body { padding: 1rem 1.2rem; }
@media (max-width: 959px) { .wide { grid-template-columns: 130px minmax(0, 1fr); } }
</style>
