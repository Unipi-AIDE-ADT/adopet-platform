<script setup>
import { RouterView, useRoute } from 'vue-router'
import AppFooter from '@/shared/layout/AppFooter.vue'
import AppHeader from '@/shared/layout/AppHeader.vue'

const route = useRoute()
</script>

<template>
  <a class="skip" href="#content">Skip to content</a>
  <AppHeader v-if="!route.meta.bare" />
  <main id="content" tabindex="-1">
    <RouterView />
  </main>
  <AppFooter v-if="!route.meta.bare" />
</template>
