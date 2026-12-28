<script setup>
const hours = defineModel({ type: Number, required: true })
</script>

<template>
  <label class="field">
    Hours away from home on a normal day
    <span class="big-num">{{ hours }}<small>{{ hours === 1 ? 'hour' : 'hours' }}</small></span>
    <input v-model.number="hours" type="range" min="0" max="24" :style="{ '--p': `${(hours / 24) * 100}%` }">
    <span class="range-ends"><span>0</span><span>12</span><span>24</span></span>
  </label>
</template>
