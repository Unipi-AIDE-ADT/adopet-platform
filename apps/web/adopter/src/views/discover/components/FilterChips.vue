<script setup>
import { computed } from 'vue'
import { SIZES, SPECIES, TRAITS } from '@/shared/utils/constants'
import { MAX_AGE } from '../filters'

const props = defineProps({
  filters: { type: Object, required: true },
})
defineEmits(['change'])

/** One chip per filter in use; "without" is what changes when the chip is removed. */
const chips = computed(() => {
  const f = props.filters
  const list = []
  if (f.species) list.push({ label: SPECIES[f.species], without: { species: null, breed: null } })
  if (f.breed) list.push({ label: f.breed, without: { breed: null } })
  if (f.size) list.push({ label: SIZES[f.size], without: { size: null } })
  if (f.minAge > 0 || f.maxAge < MAX_AGE) {
    list.push({ label: `${f.minAge}–${f.maxAge}${f.maxAge === MAX_AGE ? '+' : ''} years`, without: { minAge: 0, maxAge: MAX_AGE } })
  }
  if (f.distance) list.push({ label: `Within ${f.distance} km`, without: { distance: null } })
  for (const trait of f.traits) {
    list.push({ label: TRAITS[trait], without: { traits: f.traits.filter((t) => t !== trait) } })
  }
  return list
})
</script>

<template>
  <ul v-if="chips.length" class="chips" aria-label="Filters in use">
    <li v-for="chip in chips" :key="chip.label">
      <button type="button" :aria-label="`Remove filter: ${chip.label}`" @click="$emit('change', chip.without)">
        {{ chip.label }} <span aria-hidden="true">×</span>
      </button>
    </li>
  </ul>
</template>

<style scoped>
.chips { display: flex; flex-wrap: wrap; gap: .45rem; margin: 1rem 0 .2rem; padding: 0; list-style: none; }
button { border: 1px solid #b9cfee; background: var(--accent-soft); color: var(--accent-2); padding: .3rem .55rem .3rem .8rem; border-radius: 999px; display: inline-flex; gap: .4rem; align-items: center; font-size: .84rem; font-weight: 500; }
span { width: 1.1rem; height: 1.1rem; border-radius: 50%; display: grid; place-items: center; background: rgba(29, 95, 180, .12); line-height: 1; }
button:hover span { background: var(--accent); color: #fff; }
</style>
