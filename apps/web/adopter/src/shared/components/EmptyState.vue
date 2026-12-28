<script setup>
defineProps({
  title: { type: String, required: true },
  label: { type: String, default: '' },
  heading: { type: String, default: 'h2' },
})
</script>

<template>
  <section class="empty">
    <p v-if="label" class="smallcaps">{{ label }}</p>
    <component :is="heading" class="title">{{ title }}</component>
    <slot />
  </section>
</template>

<style scoped>
.empty { margin: 1.5rem auto 0; padding: 2.5rem 1.5rem; max-width: 34rem; text-align: center; background: var(--card); border: 1px dashed var(--line-2); border-radius: var(--r); }
.title { font-size: 1.8rem; margin: .4rem 0; }
</style>
