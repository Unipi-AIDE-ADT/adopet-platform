<script setup>
import HoursField from '@/shared/components/form/HoursField.vue'
import SwitchField from '@/shared/components/form/SwitchField.vue'

const profile = defineModel({ type: Object, required: true })
</script>

<template>
  <HoursField v-model="profile.hoursAwayDaily" />
  <SwitchField v-model="profile.household.hasChildren" label="Children live here" hint="Animals that are not used to children are left out" />
</template>
