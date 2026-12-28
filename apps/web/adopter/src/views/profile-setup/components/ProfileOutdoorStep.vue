<script setup>
import SwitchField from '@/shared/components/form/SwitchField.vue'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <p class="muted">Some animals need a garden. Without one, they are not shown as a match.</p>
  <SwitchField v-model="profile.housing.hasGarden" label="Garden" hint="A private outdoor space" />
</template>
