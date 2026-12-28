<script setup>
import EmptyState from '@/shared/components/EmptyState.vue'

defineOptions({ name: 'DiscoverView' })
</script>

<template>
  <div class="page">
    <h1>Animals</h1>
    <EmptyState title="The animals will appear here soon." />
  </div>
</template>
