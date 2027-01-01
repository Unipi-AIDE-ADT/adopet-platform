<script setup>
import { computed, reactive, watch } from 'vue'
import { SIZES, SPECIES, TRAITS } from '@/shared/utils/constants'
import { MAX_AGE, MAX_DISTANCE } from '../filters'

const MIN_DISTANCE = 5
const HOME_TRAITS = ['GOOD_WITH_CHILDREN', 'GOOD_WITH_PETS', 'APARTMENT_FRIENDLY']
const OTHER_TRAITS = Object.keys(TRAITS).filter((trait) => !HOME_TRAITS.includes(trait))

const props = defineProps({
  filters: { type: Object, required: true },
  breeds: { type: Array, required: true },
  locating: Boolean,                            // the browser is looking for the user's location
  notice: { type: String, default: '' },        // why there is no location
})
const emit = defineEmits(['change', 'reset'])

const breedsOfSpecies = computed(() => props.breeds.filter((breed) => breed.species === props.filters.species))

// The sliders move here first; the list is searched when the user lets go.
const slider = reactive({ age1: 0, age2: MAX_AGE, distance: 25 })
watch(() => props.filters, (filters) => {
  slider.age1 = filters.minAge
  slider.age2 = filters.maxAge
  slider.distance = filters.distance ?? 25
}, { immediate: true })

const minAge = computed(() => Math.min(slider.age1, slider.age2))
const maxAge = computed(() => Math.max(slider.age1, slider.age2))
const ageLabel = computed(() => `${minAge.value}–${maxAge.value}${maxAge.value === MAX_AGE ? '+' : ''} years`)
const distanceFill = computed(() => `${((slider.distance - MIN_DISTANCE) / (MAX_DISTANCE - MIN_DISTANCE)) * 100}%`)

function toggleTrait(trait) {
  const { traits } = props.filters
  emit('change', { traits: traits.includes(trait) ? traits.filter((t) => t !== trait) : [...traits, trait] })
}

function toggleDistance(event) {
  // The switch follows the filter, which turns on only once there is a location.
  event.target.checked = props.filters.distance !== null
  if (props.locating) return
  emit('change', { distance: props.filters.distance === null ? slider.distance : null })
}
</script>

<template>
  <form class="filter-body" @submit.prevent>
    <fieldset>
      <legend>Species</legend>
      <label>
        <input type="radio" name="species" :checked="!filters.species" @change="emit('change', { species: null, breed: null })"> All
      </label>
      <label v-for="(label, value) in SPECIES" :key="value">
        <input type="radio" name="species" :checked="filters.species === value" @change="emit('change', { species: value, breed: null })"> {{ label }}
      </label>
    </fieldset>

    <fieldset>
      <legend>Breed</legend>
      <select
        :value="filters.breed ?? ''"
        :disabled="!filters.species"
        aria-label="Breed"
        @change="emit('change', { breed: $event.target.value || null })"
      >
        <option value="">{{ filters.species ? 'Any breed' : 'Choose a species' }}</option>
        <option v-for="breed in breedsOfSpecies" :key="breed.name" :value="breed.name">{{ breed.name }}</option>
      </select>
    </fieldset>

    <fieldset>
      <legend>Size</legend>
      <label>
        <input type="radio" name="size" :checked="!filters.size" @change="emit('change', { size: null })"> Any
      </label>
      <label v-for="(label, value) in SIZES" :key="value">
        <input type="radio" name="size" :checked="filters.size === value" @change="emit('change', { size: value })"> {{ label }}
      </label>
    </fieldset>

    <fieldset class="range">
      <legend>Age</legend>
      <span class="value">{{ ageLabel }}</span>
      <div class="dual" :style="{ '--lo': minAge / MAX_AGE, '--hi': maxAge / MAX_AGE }">
        <input v-model.number="slider.age1" type="range" min="0" :max="MAX_AGE" aria-label="Age in years, first end" @change="emit('change', { minAge, maxAge })">
        <input v-model.number="slider.age2" type="range" min="0" :max="MAX_AGE" aria-label="Age in years, second end" @change="emit('change', { minAge, maxAge })">
      </div>
      <div class="range-ends"><span>0</span><span>{{ MAX_AGE }}+ years</span></div>
    </fieldset>

    <fieldset class="range">
      <legend>Distance</legend>
      <label class="switch compact">
        Near me
        <input
          type="checkbox"
          role="switch"
          :checked="filters.distance !== null"
          :aria-disabled="locating"
          @change="toggleDistance"
        >
      </label>
      <p v-if="locating" class="hint" role="status">Finding your location. Your browser may ask for permission.</p>
      <p v-else-if="notice" class="hint" role="status">{{ notice }}</p>
      <template v-if="filters.distance !== null">
        <span class="value">Within {{ slider.distance }} km</span>
        <input
          v-model.number="slider.distance"
          type="range"
          :min="MIN_DISTANCE"
          :max="MAX_DISTANCE"
          step="5"
          :style="{ '--p': distanceFill }"
          aria-label="Maximum distance in kilometres"
          @change="emit('change', { distance: slider.distance })"
        >
        <div class="range-ends"><span>{{ MIN_DISTANCE }} km</span><span>{{ MAX_DISTANCE }} km</span></div>
      </template>
    </fieldset>

    <fieldset v-for="group in [{ title: 'Home life', traits: HOME_TRAITS }, { title: 'Traits', traits: OTHER_TRAITS }]" :key="group.title">
      <legend>{{ group.title }}</legend>
      <label v-for="trait in group.traits" :key="trait">
        <input type="checkbox" :checked="filters.traits.includes(trait)" @change="toggleTrait(trait)"> {{ TRAITS[trait] }}
      </label>
    </fieldset>

    <button type="button" class="texty" @click="emit('reset')">Reset all filters</button>
  </form>
</template>

<style scoped>
.filter-body { background: var(--card); border: 1px solid var(--line); border-radius: var(--r); padding: .4rem 1.1rem 1rem; }
fieldset { border: 0; border-top: 1px solid var(--line); margin: 0; padding: 0 0 .8rem; min-width: 0; }
fieldset:first-child { border-top: 0; }
legend { float: left; width: 100%; padding: 1rem 0 .5rem; font-size: .72rem; letter-spacing: .12em; text-transform: uppercase; color: var(--muted); font-weight: 700; }
legend + * { clear: both; }
label { display: flex; gap: .6rem; align-items: flex-start; padding: .3rem .4rem; margin: 0 -.4rem; border-radius: 8px; font-size: .93rem; cursor: pointer; }
label:hover { background: var(--paper); }
select { width: 100%; }
select:disabled { color: var(--muted); cursor: not-allowed; }
.switch.compact { padding: .3rem .4rem; }
.switch input[aria-disabled="true"] { opacity: .5; cursor: progress; }
.hint { margin: .2rem 0 .4rem; font-size: .84rem; color: var(--muted); }
.value { display: block; font-weight: 600; font-size: .92rem; color: var(--accent-2); }
</style>
