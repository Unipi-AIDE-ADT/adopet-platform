<script setup>
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import Api from '@/api'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import CompareTable from './components/CompareTable.vue'

defineOptions({ name: 'CompareView' })

const route = useRoute()

const ids = computed(() => [...new Set([route.query.ids ?? []].flat().filter(Boolean))])
const columns = ref(null)
const error = ref(null)

async function load() {
  const wanted = ids.value
  columns.value = null
  error.value = null
  if (wanted.length < 2) return
  try {
    const result = await Api.favorites.compare(wanted)
    if (wanted === ids.value) columns.value = result
  } catch (e) {
    if (wanted === ids.value) error.value = e
  }
}

watch(ids, () => {
  if (route.name === 'compare') load()
}, { immediate: true })
</script>

<template>
  <div class="page">
    <p class="crumbs smallcaps"><RouterLink to="/saved">Saved animals</RouterLink> / Compare</p>
    <h1>Compare</h1>

    <EmptyState v-if="ids.length < 2" title="Choose two or three saved animals.">
      <BaseButton to="/saved">Go to saved animals</BaseButton>
    </EmptyState>
    <EmptyState v-else-if="error" title="These animals can't be compared.">
      <p>{{ error.message }}</p>
      <!-- 400 and 403 mean the choice is wrong, so asking again would not help. -->
      <BaseButton v-if="[400, 403].includes(error.status)" to="/saved">Go to saved animals</BaseButton>
      <BaseButton v-else @click="load">Try again</BaseButton>
    </EmptyState>
    <LoadingSpinner v-else-if="!columns" />
    <CompareTable v-else :columns="columns" />
  </div>
</template>

<style scoped>
.crumbs { margin: 0; }
.crumbs a { text-decoration: none; }
h1 { margin: .3rem 0 1.2rem; }
</style>
