<script setup>
import PreferenceFields from '@/shared/components/form/PreferenceFields.vue'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <p class="muted">Leave anything open that doesn't matter to you.</p>
  <PreferenceFields v-model="profile.preferences" />
</template>
