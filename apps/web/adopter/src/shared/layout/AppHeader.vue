<script setup>
import { RouterLink } from 'vue-router'
</script>

<template>
  <header class="topbar">
    <RouterLink class="logo" to="/">
      <svg viewBox="0 0 22 28" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.75">
        <rect x="3" y="2" width="16" height="24" rx="3" />
        <circle cx="11" cy="8" r="1.6" />
      </svg>
      Adopet
    </RouterLink>
  </header>
</template>
