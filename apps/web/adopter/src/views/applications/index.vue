<script setup>
import { computed, onMounted, ref } from 'vue'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import ApplicationCard from './components/ApplicationCard.vue'

defineOptions({ name: 'ApplicationsView' })

const store = useStore()

const items = computed(() => store.state.applications.items)
const loading = ref(true)
const error = ref('')

async function load() {
  loading.value = true
  error.value = ''
  try {
    await store.dispatch('applications/load')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<template>
  <div class="page">
    <h1>My applications</h1>

    <EmptyState v-if="error" title="Your applications could not be loaded.">
      <p>{{ error }}</p>
      <BaseButton @click="load">Try again</BaseButton>
    </EmptyState>
    <LoadingSpinner v-else-if="loading && !items.length" />
    <EmptyState v-else-if="!items.length" title="You have not applied yet.">
      <p>Open an animal and click "Apply to adopt".</p>
      <BaseButton to="/">Browse the animals</BaseButton>
    </EmptyState>
    <div v-else class="list">
      <ApplicationCard v-for="item in items" :key="item.id" :application="item" />
    </div>
  </div>
</template>

<style scoped>
.list { display: grid; gap: 1rem; }
</style>
