<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import AnimalRow from '@/shared/components/animal/AnimalRow.vue'

const props = defineProps({
  without: { type: String, required: true },    // the animal of this page
})
const store = useStore()

const animals = computed(() => store.state.recommendations.alsoLiked
  .map((item) => item.animal)
  .filter((animal) => animal.id !== props.without))

onMounted(() => store.dispatch('recommendations/loadAlsoLiked'))
</script>

<template>
  <AnimalRow v-if="animals.length" title="Adopters like you also liked" :animals="animals" />
</template>
