<script setup>
defineProps({
  label: { type: String, default: 'Loading' },
})
</script>

<template>
  <p class="spinner" role="status"><span class="ring" aria-hidden="true"></span>{{ label }}</p>
</template>

<style scoped>
.spinner { display: flex; align-items: center; justify-content: center; gap: .7rem; padding: 2.5rem 1rem; margin: 0; color: var(--muted); }
.ring { width: 1.3rem; height: 1.3rem; border: 2.5px solid var(--line-2); border-top-color: var(--accent); border-radius: 50%; animation: turn .8s linear infinite; }
@keyframes turn { to { transform: rotate(360deg); } }
</style>
