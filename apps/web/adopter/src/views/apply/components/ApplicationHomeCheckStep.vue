<script setup>
import ChoicePills from '@/shared/components/form/ChoicePills.vue'
import HomeFields from '@/shared/components/form/HomeFields.vue'
import SwitchField from '@/shared/components/form/SwitchField.vue'
import { SPECIES } from '@/shared/utils/constants'

defineProps({
  animal: { type: Object, required: true },
})
const profile = defineModel('profile', { type: Object, required: true })
</script>

<template>
  <p class="muted">Where {{ animal.name }} would live. Changes are saved to your home profile too.</p>
  <HomeFields v-model="profile" />
  <div class="stack more">
    <SwitchField v-model="profile.housing.hasGarden" label="Garden" hint="A private outdoor space" />
    <SwitchField v-model="profile.household.hasChildren" label="Children live here" />
  </div>
  <ChoicePills v-model="profile.household.otherPets" legend="Other pets at home" :options="SPECIES" />
</template>

<style scoped>
.more { margin: .6rem 0 1.2rem; }
</style>
