<script setup>
import ExperienceField from '@/shared/components/form/ExperienceField.vue'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <ExperienceField v-model="profile.experience" />
</template>
