<script setup>
import ChoicePills from '@/shared/components/form/ChoicePills.vue'
import { SPECIES } from '@/shared/utils/constants'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <p class="muted">Some animals need to be the only pet. Leave this empty if you have none.</p>
  <ChoicePills v-model="profile.household.otherPets" legend="Pets at home" :options="SPECIES" />
</template>
