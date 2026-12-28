<script setup>
import apartmentPhoto from '@/assets/images/apartment.jpg'
import housePhoto from '@/assets/images/house.jpg'
import ChoiceCards from '@/shared/components/form/ChoiceCards.vue'
import SwitchField from '@/shared/components/form/SwitchField.vue'
import { HOUSING_TYPES } from '@/shared/utils/constants'

const HOMES = [
  { value: 'APARTMENT', title: HOUSING_TYPES.APARTMENT, image: apartmentPhoto },
  { value: 'HOUSE', title: HOUSING_TYPES.HOUSE, image: housePhoto },
]

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <div class="stack">
    <ChoiceCards v-model="profile.housing.type" class="homes" legend="Kind of home" :options="HOMES" />
    <div class="fgrid">
      <label class="field">City
        <input v-model.trim="profile.city" type="text" autocomplete="address-level2" maxlength="100" required>
      </label>
      <label class="field">Living space
        <span class="suffix"><input v-model.number="profile.housing.areaSqm" type="number" min="10" max="2000" step="1" required><em>m²</em></span>
      </label>
    </div>
    <SwitchField v-model="profile.housing.isRented" label="Rented home" hint="Check that your lease allows pets" />
  </div>
</template>

<style scoped>
.homes { grid-template-columns: repeat(2, minmax(0, 1fr)); margin-bottom: .6rem; }
</style>
