<script setup>
import { SIZES, SPECIES, TRAITS } from '@/shared/utils/constants'
import ChoicePills from './ChoicePills.vue'

const preferences = defineModel({ type: Object, required: true })
</script>

<template>
  <div class="groups">
    <ChoicePills v-model="preferences.species" legend="Species" :options="SPECIES" />
    <ChoicePills v-model="preferences.sizes" legend="Size" :options="SIZES" />
    <div class="fgrid">
      <label class="field">Youngest
        <span class="suffix"><input v-model.number="preferences.minAgeMonths" type="number" min="0" max="600" step="1"><em>months</em></span>
      </label>
      <label class="field">Oldest
        <span class="suffix"><input v-model.number="preferences.maxAgeMonths" type="number" min="0" max="600" step="1"><em>months</em></span>
      </label>
    </div>
    <ChoicePills v-model="preferences.traits" legend="Traits" :options="TRAITS" />
  </div>
</template>

<style scoped>
.groups { display: grid; gap: 1.2rem; }
.suffix input { padding-right: 5rem !important; }
</style>
