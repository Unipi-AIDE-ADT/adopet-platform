<script setup>
import { RouterLink } from 'vue-router'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'
import { ANIMAL_STATUS, EXPERIENCE_LEVELS, SIZES, TRAITS } from '@/shared/utils/constants'
import { formatAge } from '@/shared/utils/formatters'

defineProps({
  columns: { type: Array, required: true },    // [{ animal, requirements, vaccinated, neutered, match }]
})

const NONE = '–'
const yesNo = (value) => (value ? 'Yes' : 'No')

/** A row about what the animal needs; the shelter may not have recorded that. */
const need = (label, text) => ({ label, text: ({ requirements }) => (requirements ? text(requirements) : NONE) })

const ROWS = [
  { label: 'Match', text: ({ match }) => (!match ? NONE : match.excluded ? `Not a match: ${match.reason}` : `${match.score}%`) },
  { label: 'Status', text: ({ animal }) => ANIMAL_STATUS[animal.status] },
  { label: 'Breed', text: ({ animal }) => animal.breed || NONE },
  { label: 'Age', text: ({ animal }) => formatAge(animal.ageMonths) },
  { label: 'Size', text: ({ animal }) => SIZES[animal.size] ?? NONE },
  { label: 'Traits', text: ({ animal }) => (animal.traits ?? []).map((trait) => TRAITS[trait]).join(', ') || NONE },
  need('Experience needed', (r) => EXPERIENCE_LEVELS[r.minExperience] ?? 'Any'),
  need('Hours alone, at most', (r) => r.maxHoursAlone ?? 'No limit recorded'),
  need('Can live with children', (r) => yesNo(r.okWithChildren)),
  need('Can live with other pets', (r) => yesNo(r.okWithOtherPets)),
  need('Needs a garden', (r) => yesNo(r.needsGarden)),
  { label: 'Vaccinated', text: (column) => yesNo(column.vaccinated) },
  { label: 'Neutered', text: (column) => yesNo(column.neutered) },
  { label: 'Shelter', text: ({ animal }) => [animal.shelterName, animal.shelterCity].filter(Boolean).join(', ') || NONE },
]
</script>

<template>
  <div class="scroll" tabindex="0" role="region" aria-label="Comparison">
    <table>
      <thead>
        <tr>
          <td></td>
          <th v-for="{ animal } in columns" :key="animal.id" scope="col">
            <AnimalPhoto class="photo" :src="animal.photoUrl" ratio="1 / 1" />
            <RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink>
          </th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in ROWS" :key="row.label">
          <th scope="row">{{ row.label }}</th>
          <td v-for="column in columns" :key="column.animal.id">{{ row.text(column) }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.scroll { overflow-x: auto; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
table { width: 100%; border-collapse: collapse; font-size: .94rem; }
th, td { min-width: 9.5rem; padding: .7rem .9rem; text-align: left; vertical-align: top; border-bottom: 1px solid var(--line); }
tbody tr:last-child > * { border-bottom: 0; }
thead th { font-family: var(--serif); font-size: 1.4rem; }
thead a { color: var(--ink); text-decoration: none; }
thead a:hover { color: var(--accent); }
.photo { max-width: 180px; margin-bottom: .5rem; border-radius: var(--r-sm); }
tbody th, thead td { position: sticky; left: 0; background: var(--card); }
tbody th { font-weight: 600; color: var(--muted); }

@media (max-width: 720px) {
  tbody th, thead td { min-width: 6.5rem; max-width: 6.5rem; padding: .6rem; font-size: .84rem; }
}
</style>
