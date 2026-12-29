<script setup>
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'
import BaseButton from '@/shared/components/BaseButton.vue'
import { ANIMAL_STATUS } from '@/shared/utils/constants'
import { formatAge } from '@/shared/utils/formatters'

const props = defineProps({
  animal: { type: Object, required: true },
  score: { type: Number, default: null },
  hasProfile: { type: Boolean, default: null },
})
const store = useStore()

const match = computed(() => {
  if (props.score !== null) return `${props.score}% match`
  return props.hasProfile ? 'Not a match' : null
})
const facts = computed(() => [props.animal.breed, formatAge(props.animal.ageMonths), match.value].filter(Boolean).join(' · '))
const place = computed(() => [props.animal.shelterName, props.animal.shelterCity].filter(Boolean).join(' · '))

const selected = computed(() => store.state.favorites.selected.includes(props.animal.id))
const blocked = computed(() => !selected.value && store.getters['favorites/selectionFull'])

function select(event) {
  store.commit('favorites/select', { id: props.animal.id, on: event.target.checked })
}

const removing = ref(false)
const error = ref('')

async function remove() {
  removing.value = true
  error.value = ''
  try {
    await store.dispatch('favorites/toggle', props.animal.id)
  } catch (e) {
    error.value = e.message
  } finally {
    removing.value = false
  }
}
</script>

<template>
  <li>
    <AnimalPhoto class="photo" :src="animal.photoUrl" ratio="1 / 1" />
    <div class="text">
      <h2><RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink></h2>
      <p class="smallcaps">{{ facts }}</p>
      <p>{{ ANIMAL_STATUS[animal.status] }}<span class="muted"> · {{ place }}</span></p>
      <p v-if="error" class="field-error" role="alert">{{ error }}</p>
    </div>
    <div class="actions">
      <label :class="{ blocked }">
        <input type="checkbox" :checked="selected" :disabled="blocked" :aria-label="`Compare ${animal.name}`" @change="select">
        Compare
      </label>
      <BaseButton variant="line" :loading="removing" :aria-label="`Remove ${animal.name}`" @click="remove">Remove</BaseButton>
    </div>
  </li>
</template>

<style scoped>
li { display: grid; grid-template-columns: 96px minmax(0, 1fr) auto; gap: 1.1rem; align-items: center; padding: .7rem 1rem .7rem .7rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.photo { border-radius: var(--r-sm); }
h2 { margin: 0; font-size: 1.6rem; line-height: 1.05; overflow-wrap: anywhere; }
h2 a { color: inherit; text-decoration: none; }
h2 a:hover { color: var(--accent); }
.text p { margin: .25rem 0 0; font-size: .92rem; }
.actions { display: flex; gap: 1rem; align-items: center; }
label { display: flex; gap: .45rem; align-items: center; font-size: .9rem; font-weight: 500; cursor: pointer; }
label input { margin: 0; }
.blocked { color: var(--muted); cursor: not-allowed; }

@media (max-width: 720px) {
  li { grid-template-columns: 72px minmax(0, 1fr); gap: .7rem .9rem; }
  .actions { grid-column: 1 / -1; justify-content: space-between; }
}
</style>
