<script setup>
import { useId } from 'vue'

defineProps({
  legend: { type: String, required: true },
  options: { type: Array, required: true },     // [{ value, title, text, image }]
})
const chosen = defineModel({ type: String, default: null })
const name = useId()
</script>

<template>
  <fieldset class="opts">
    <legend>{{ legend }}</legend>
    <label v-for="option in options" :key="option.value" class="opt">
      <input v-model="chosen" type="radio" :name="name" :value="option.value" required>
      <span>
        <img v-if="option.image" :src="option.image" alt="">
        <b>{{ option.title }}</b>
        <small v-if="option.text">{{ option.text }}</small>
      </span>
    </label>
  </fieldset>
</template>

<style scoped>
img { display: block; width: calc(100% + 1.6rem); aspect-ratio: 1; object-fit: cover; margin-bottom: .6rem; border-radius: 6px; }
</style>
