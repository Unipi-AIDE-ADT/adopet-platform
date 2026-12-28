<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  src: { type: String, default: null },
  alt: { type: String, default: '' },
  ratio: { type: String, default: '4 / 5' },
})

const failed = ref(false)
watch(() => props.src, () => {
  failed.value = false
})
</script>

<template>
  <span class="frame" :style="{ aspectRatio: ratio }">
    <img v-if="src && !failed" :src="src" :alt="alt" loading="lazy" decoding="async" @error="failed = true">
    <span v-else class="none">No photo yet</span>
  </span>
</template>

<style scoped>
.frame { display: block; position: relative; overflow: hidden; width: 100%; background: var(--photo); border-radius: var(--r-sm); }
img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; object-position: center 20%; }
.none { position: absolute; inset: 0; display: grid; place-items: center; color: var(--muted); font-size: .85rem; }
</style>
