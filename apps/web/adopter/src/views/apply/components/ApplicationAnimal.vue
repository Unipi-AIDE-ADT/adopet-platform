<script setup>
import { computed } from 'vue'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'
import { ANIMAL_STATUS, EXPERIENCE_LEVELS, SIZES } from '@/shared/utils/constants'
import { formatAge } from '@/shared/utils/formatters'

const props = defineProps({
  animal: { type: Object, required: true },
})

const facts = computed(() => [props.animal.breed, formatAge(props.animal.ageMonths), SIZES[props.animal.size]].filter(Boolean).join(' · '))

const needs = computed(() => {
  const r = props.animal.requirements
  if (!r) return []
  return [
    ['Experience', EXPERIENCE_LEVELS[r.minExperience] ?? 'Any'],
    ['Time alone', r.maxHoursAlone == null ? 'No limit recorded' : `Up to ${r.maxHoursAlone} hours a day`],
    ['Garden needed', r.needsGarden ? 'Yes' : 'No'],
    ['With children', r.okWithChildren ? 'Yes' : 'No'],
    ['With other pets', r.okWithOtherPets ? 'Yes' : 'No'],
  ]
})
</script>

<template>
  <aside :aria-label="`About ${animal.name}`">
    <AnimalPhoto class="photo" :src="animal.photoUrls?.[0]" ratio="4 / 3" />
    <div class="body">
      <p class="smallcaps">{{ ANIMAL_STATUS[animal.status] }} · {{ animal.shelterName }}</p>
      <h2>{{ animal.name }}</h2>
      <p class="muted">{{ facts }}</p>
      <dl v-if="needs.length" class="kv">
        <template v-for="[label, text] in needs" :key="label">
          <dt>{{ label }}</dt><dd>{{ text }}</dd>
        </template>
      </dl>
    </div>
  </aside>
</template>

<style scoped>
aside { position: sticky; top: calc(var(--top) + 1rem); overflow: hidden; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.body { padding: 1.1rem 1.2rem 1.3rem; }
.body p { margin: 0; }
h2 { margin: .3rem 0; font-size: 1.7rem; line-height: 1.05; overflow-wrap: anywhere; }
.kv { margin: 1rem 0 0; grid-template-columns: 8rem 1fr; font-size: .92rem; }

@media (max-width: 959px) {
  aside { position: static; }
}
</style>
