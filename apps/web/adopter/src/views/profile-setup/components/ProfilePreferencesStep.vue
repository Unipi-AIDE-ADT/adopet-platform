<script setup>
import ChoicePills from '@/shared/components/form/ChoicePills.vue'
import { SIZES, SPECIES, TRAITS } from '@/shared/utils/constants'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <p class="muted">Leave anything open that doesn't matter to you.</p>
  <div class="groups">
    <ChoicePills v-model="profile.preferences.species" legend="Species" :options="SPECIES" />
    <ChoicePills v-model="profile.preferences.sizes" legend="Size" :options="SIZES" />
    <div class="fgrid">
      <label class="field">Youngest
        <span class="suffix"><input v-model.number="profile.preferences.minAgeMonths" type="number" min="0" max="600" step="1"><em>months</em></span>
      </label>
      <label class="field">Oldest
        <span class="suffix"><input v-model.number="profile.preferences.maxAgeMonths" type="number" min="0" max="600" step="1"><em>months</em></span>
      </label>
    </div>
    <ChoicePills v-model="profile.preferences.traits" legend="Traits" :options="TRAITS" />
  </div>
</template>

<style scoped>
.groups { display: grid; gap: 1.2rem; }
.suffix input { padding-right: 5rem !important; }
</style>
