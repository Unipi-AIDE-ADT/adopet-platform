<script setup>
import { nextTick, ref, watch } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import AppFooter from '@/shared/layout/AppFooter.vue'
import AppHeader from '@/shared/layout/AppHeader.vue'

const route = useRoute()
const content = ref(null)
const announcement = ref('')

// The browser does not notice a page change inside the app. So the keyboard focus moves to the
// new page, and a screen reader hears its title. Filters and steps change only the query, not the path.
watch(() => route.path, async () => {
  await nextTick()
  content.value.focus({ preventScroll: true })
  announcement.value = route.meta.title ?? ''
})
</script>

<template>
  <a class="skip" href="#content">Skip to content</a>
  <p class="sr-only" role="status">{{ announcement }}</p>
  <AppHeader v-if="!route.meta.bare" />
  <main id="content" ref="content" tabindex="-1">
    <RouterView />
  </main>
  <AppFooter v-if="!route.meta.bare" />
</template>
