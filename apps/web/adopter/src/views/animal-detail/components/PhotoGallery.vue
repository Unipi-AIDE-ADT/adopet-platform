<script setup>
import { ref } from 'vue'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'

defineProps({
  photos: { type: Array, required: true },
  name: { type: String, required: true },
})

const current = ref(0)
</script>

<template>
  <div>
    <AnimalPhoto class="large" :src="photos[current]" :alt="`${name}, photo ${current + 1}`" />
    <div v-if="photos.length > 1" class="thumbs">
      <button
        v-for="(photo, index) in photos"
        :key="photo"
        type="button"
        :aria-label="`Show photo ${index + 1}`"
        :aria-current="index === current"
        @click="current = index"
      >
        <AnimalPhoto :src="photo" ratio="1 / 1" />
      </button>
    </div>
  </div>
</template>

<style scoped>
.large { border-radius: var(--r); }
.thumbs { display: flex; flex-wrap: wrap; gap: .5rem; margin-top: .6rem; }
button { width: 72px; padding: 0; border: 2px solid transparent; background: none; border-radius: 12px; }
button[aria-current="true"] { border-color: var(--accent); }
</style>
