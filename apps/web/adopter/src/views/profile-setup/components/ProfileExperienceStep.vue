<script setup>
import ChoiceCards from '@/shared/components/form/ChoiceCards.vue'
import { EXPERIENCE_LEVELS } from '@/shared/utils/constants'

const LEVELS = [
  { value: 'BEGINNER', title: EXPERIENCE_LEVELS.BEGINNER, text: 'First pet, or first of this species' },
  { value: 'INTERMEDIATE', title: EXPERIENCE_LEVELS.INTERMEDIATE, text: 'Has looked after one before' },
  { value: 'EXPERT', title: EXPERIENCE_LEVELS.EXPERT, text: 'Years of care, can handle special needs' },
]

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <ChoiceCards v-model="profile.experience" class="levels" legend="Experience with animals" :options="LEVELS" />
</template>

<style scoped>
.levels { grid-template-columns: 1fr; }
</style>
