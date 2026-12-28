<script setup>
import { nextTick, ref, watch } from 'vue'
import BaseButton from './BaseButton.vue'

const props = defineProps({
  titles: { type: Array, required: true },
  step: { type: Number, required: true },       // 1 for the first step
  finishLabel: { type: String, required: true },
  sending: Boolean,
  error: { type: String, default: '' },
})
defineEmits(['back', 'next'])

// Each new step starts at its title, for the eye and for screen readers.
const title = ref(null)
watch(() => props.step, async () => {
  await nextTick()
  title.value.focus({ preventScroll: true })
  title.value.scrollIntoView({ block: 'center', behavior: 'instant' })
})
</script>

<template>
  <form @submit.prevent="$emit('next')">
    <div class="progress" aria-hidden="true"><span :style="{ width: `${(step / titles.length) * 100}%` }"></span></div>
    <p class="smallcaps">Step {{ step }} of {{ titles.length }}</p>
    <h1 ref="title" tabindex="-1">{{ titles[step - 1] }}</h1>

    <slot />

    <p class="form-error" role="alert">{{ error }}</p>
    <div class="foot">
      <BaseButton v-if="step > 1" variant="line" :disabled="sending" @click="$emit('back')">Back</BaseButton>
      <slot v-else name="leave" />
      <BaseButton type="submit" :loading="sending">{{ step === titles.length ? finishLabel : 'Continue' }}</BaseButton>
    </div>
  </form>
</template>

<style scoped>
.progress { height: 6px; background: var(--paper-2); border-radius: 999px; overflow: hidden; margin: 0 0 1.4rem; }
.progress span { display: block; height: 100%; background: var(--accent); border-radius: 999px; transition: width .3s ease; }
h1:focus { outline: none; }
.foot { display: flex; justify-content: space-between; align-items: center; gap: .8rem; margin-top: 1.75rem; padding-top: 1.25rem; border-top: 1px solid var(--line); }
</style>
