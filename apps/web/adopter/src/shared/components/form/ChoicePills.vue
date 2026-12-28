<script setup>
defineProps({
  legend: { type: String, required: true },
  options: { type: Object, required: true },    // { VALUE: 'Text' }, as in constants.js
})
const chosen = defineModel({ type: Array, required: true })
</script>

<template>
  <fieldset class="choices">
    <legend>{{ legend }}</legend>
    <label v-for="(text, value) in options" :key="value" class="choice">
      <input v-model="chosen" type="checkbox" :value="value"><span>{{ text }}</span>
    </label>
  </fieldset>
</template>
