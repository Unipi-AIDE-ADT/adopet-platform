<script setup>
import { computed } from 'vue'
import BaseButton from './BaseButton.vue'

const props = defineProps({
  shown: { type: Number, required: true },
  total: { type: Number, required: true },
  loading: Boolean,
  error: { type: String, default: '' },
})
defineEmits(['more'])

const left = computed(() => (props.total - props.shown).toLocaleString('en-GB'))
</script>

<template>
  <div class="more">
    <p class="form-error" role="alert">{{ error }}</p>
    <BaseButton variant="line" :loading="loading" @click="$emit('more')">
      {{ loading ? 'Loading' : `Load more · ${left} left` }}
    </BaseButton>
  </div>
</template>

<style scoped>
.more { display: flex; flex-direction: column; align-items: center; margin-top: 2rem; }
</style>
