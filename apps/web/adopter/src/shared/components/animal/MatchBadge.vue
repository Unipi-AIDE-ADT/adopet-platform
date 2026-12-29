<script setup>
defineProps({
  score: { type: Number, required: true },
})
</script>

<template>
  <span class="tag" role="img" :aria-label="`${score}% match`">{{ score }}%</span>
</template>

<style scoped>
.tag { display: flex; align-items: flex-end; justify-content: center; width: 3.3rem; height: 4rem; padding-bottom: .5rem; background: radial-gradient(circle at 50% .72rem, transparent .27rem, #fff .31rem); border: 1.5px solid var(--accent); border-radius: .4rem .4rem 1rem 1rem; box-shadow: 0 2px 6px rgba(19, 35, 63, .12); font-family: var(--serif); font-size: .98rem; font-weight: 600; line-height: 1; letter-spacing: -.03em; color: var(--accent-2); }
</style>
