<script setup>
import { EXPERIENCE_LEVELS } from '@/shared/utils/constants'
import ChoiceCards from './ChoiceCards.vue'

const LEVELS = [
  { value: 'BEGINNER', title: EXPERIENCE_LEVELS.BEGINNER, text: 'First pet, or first of this species' },
  { value: 'INTERMEDIATE', title: EXPERIENCE_LEVELS.INTERMEDIATE, text: 'Has looked after one before' },
  { value: 'EXPERT', title: EXPERIENCE_LEVELS.EXPERT, text: 'Years of care, can handle special needs' },
]

const experience = defineModel({ type: String, default: null })
</script>

<template>
  <ChoiceCards v-model="experience" class="levels" legend="Experience with animals" :options="LEVELS" />
</template>

<style scoped>
.levels { grid-template-columns: 1fr; }
</style>
