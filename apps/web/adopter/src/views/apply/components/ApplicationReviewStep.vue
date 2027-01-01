<script setup>
import { computed } from 'vue'
import { EXPERIENCE_LEVELS, HOUSING_TYPES, SPECIES, VISIT_TIMES } from '@/shared/utils/constants'

const props = defineProps({
  animal: { type: Object, required: true },
  profile: { type: Object, required: true },
  visit: { type: Object, required: true },
  sending: Boolean,
})
defineEmits(['edit'])

const names = (values, texts) => values.map((value) => texts[value] ?? value).join(', ')
const yesNo = (value) => (value ? 'Yes' : 'No')

const sections = computed(() => {
  const { city, housing, household, experience, hoursAwayDaily } = props.profile
  return [
    {
      step: 1,
      title: 'Home',
      rows: [
        ['City', city],
        ['Home', `${HOUSING_TYPES[housing.type]}, ${housing.areaSqm} m²`],
        ['Rented', yesNo(housing.isRented)],
        ['Garden', yesNo(housing.hasGarden)],
        ['Children', yesNo(household.hasChildren)],
        ['Other pets', names(household.otherPets, SPECIES) || 'None'],
      ],
    },
    {
      step: 2,
      title: 'Experience',
      rows: [
        ['Level', EXPERIENCE_LEVELS[experience]],
        ['Hours away', `${hoursAwayDaily} a day`],
      ],
    },
    {
      step: 3,
      title: 'Meet and greet',
      rows: [
        ['Visit', names(props.visit.times, VISIT_TIMES) || 'Any time'],
        ['Note', props.visit.note || 'No note'],
      ],
    },
  ]
})
</script>

<template>
  <p class="muted">Check everything once. The shelter gets a copy of these details as they are now.</p>
  <section v-for="section in sections" :key="section.step">
    <header>
      <h2>{{ section.title }}</h2>
      <button type="button" class="texty" :aria-label="`Edit ${section.title}`" :disabled="sending" @click="$emit('edit', section.step)">Edit</button>
    </header>
    <dl class="kv">
      <template v-for="[label, text] in section.rows" :key="label">
        <dt>{{ label }}</dt><dd>{{ text }}</dd>
      </template>
    </dl>
  </section>
  <label class="consent">
    <input type="checkbox" required>
    <span>The details above are correct, and {{ animal.shelterName }} may contact me about {{ animal.name }}.</span>
  </label>
</template>

<style scoped>
section { margin-bottom: .9rem; padding: .9rem 1.1rem; border: 1px solid var(--line); border-radius: var(--r-sm); }
header { display: flex; justify-content: space-between; align-items: center; margin-bottom: .5rem; }
h2 { margin: 0; font-size: 1.15rem; }
.texty { padding: .2rem .5rem; color: var(--accent); font-size: .9rem; }
.kv { margin: 0; }
dd { white-space: pre-line; }
.consent { display: flex; gap: .7rem; align-items: flex-start; margin-top: 1.2rem; font-size: .94rem; cursor: pointer; }
.consent input { flex: none; margin: .15rem 0 0; }
</style>
