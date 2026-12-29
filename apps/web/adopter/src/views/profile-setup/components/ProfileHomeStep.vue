<script setup>
import HomeFields from '@/shared/components/form/HomeFields.vue'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <HomeFields v-model="profile" />
</template>
