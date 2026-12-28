<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

const props = defineProps({
  variant: { type: String, default: 'primary', validator: (v) => ['primary', 'line'].includes(v) },
  type: { type: String, default: 'button' },
  to: { type: [String, Object], default: null },
  loading: Boolean,
  disabled: Boolean,
})

const buttonClass = computed(() => (props.variant === 'line' ? 'btn-line' : 'btn'))
</script>

<template>
  <RouterLink v-if="to" :to="to" :class="buttonClass"><slot /></RouterLink>
  <button v-else :type="type" :class="buttonClass" :disabled="disabled || loading" :aria-busy="loading">
    <slot />
  </button>
</template>
