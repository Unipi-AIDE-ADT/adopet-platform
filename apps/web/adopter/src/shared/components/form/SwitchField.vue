<script setup>
defineProps({
  label: { type: String, required: true },
  hint: { type: String, default: '' },
})
const on = defineModel({ type: Boolean, required: true })
</script>

<template>
  <label class="switch">
    <span>{{ label }}<small v-if="hint">{{ hint }}</small></span>
    <input v-model="on" type="checkbox" role="switch">
  </label>
</template>
