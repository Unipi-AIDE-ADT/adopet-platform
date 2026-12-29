<script setup>
import ChoicePills from '@/shared/components/form/ChoicePills.vue'
import { VISIT_TIMES } from '@/shared/utils/constants'

defineProps({
  animal: { type: Object, required: true },
})
const visit = defineModel('visit', { type: Object, required: true })
</script>

<template>
  <p class="muted">When you could visit {{ animal.shelterName }}. The shelter reads this with your application.</p>
  <ChoicePills v-model="visit.times" class="times" legend="Good times for a first visit" :options="VISIT_TIMES" />
  <label class="field">
    Anything the shelter should know?
    <span class="hint">For example, how you would introduce {{ animal.name }} to your home.</span>
    <textarea v-model.trim="visit.note" rows="5" maxlength="2000"></textarea>
  </label>
</template>

<style scoped>
.times { margin-bottom: 1.3rem; }
</style>
