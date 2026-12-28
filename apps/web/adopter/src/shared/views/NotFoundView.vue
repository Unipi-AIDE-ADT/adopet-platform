<script setup>
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'

defineOptions({ name: 'NotFoundView' })
</script>

<template>
  <div class="page">
    <EmptyState label="Error 404" title="We can't find this page." heading="h1">
      <p>The address may be wrong, or the page may have moved.</p>
      <BaseButton to="/">Browse the animals</BaseButton>
    </EmptyState>
  </div>
</template>
