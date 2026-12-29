<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'
import { MAX_COMPARE } from '@/store/modules/favorites'

const store = useStore()

const ids = computed(() => store.state.favorites.selected)
const names = computed(() => ids.value
  .map((id) => store.state.favorites.items.find((item) => item.animal.id === id)?.animal.name)
  .join(', '))
</script>

<template>
  <section v-if="ids.length" class="bar" aria-label="Compare">
    <p role="status">
      <b>{{ names }}</b>
      <span>{{ ids.length === 1 ? 'Choose one more' : `${ids.length} of ${MAX_COMPARE}` }}</span>
    </p>
    <button type="button" class="clear" @click="store.commit('favorites/clearSelection')">Clear</button>
    <BaseButton v-if="ids.length > 1" class="go" :to="{ name: 'compare', query: { ids } }">Compare</BaseButton>
  </section>
</template>

<style scoped>
.bar { position: fixed; left: 50%; bottom: 1rem; z-index: 35; transform: translateX(-50%); width: min(620px, calc(100vw - 1.5rem)); display: flex; gap: .6rem; align-items: center; min-height: 3.6rem; padding: .5rem .6rem .5rem 1.1rem; background: var(--ink); color: #fff; border-radius: 16px; box-shadow: 0 12px 32px rgba(19, 35, 63, .28); }
p { flex: 1; min-width: 0; margin: 0; }
b, span { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
b { font-weight: 600; }
span { font-size: .82rem; color: #b8c5d8; }
.clear { padding: .5rem .8rem; border: 0; background: none; color: #fff; font-weight: 500; }
.go { background: #fff; border-color: #fff; color: var(--ink); }
</style>
