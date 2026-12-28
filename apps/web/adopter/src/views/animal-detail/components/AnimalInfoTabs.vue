<script setup>
import { computed, nextTick, ref } from 'vue'
import { EXPERIENCE_LEVELS, SEXES, TRAITS } from '@/shared/utils/constants'
import { formatDate } from '@/shared/utils/formatters'
import ShelterInfo from './ShelterInfo.vue'

const props = defineProps({
  animal: { type: Object, required: true },
})

const TABS = [
  { id: 'about', label: 'About' },
  { id: 'health', label: 'Health and medical' },
  { id: 'requirements', label: 'Requirements' },
  { id: 'shelter', label: 'Shelter' },
]

const current = ref('about')
const buttons = ref([])

const yesNo = (value) => (value ? 'Yes' : 'No')
const needs = computed(() => props.animal.requirements)
const records = computed(() => props.animal.medicalRecords ?? [])

/** The arrow keys move between tabs, as screen reader users expect. */
async function move(step) {
  const index = TABS.findIndex((tab) => tab.id === current.value)
  const next = (index + step + TABS.length) % TABS.length
  current.value = TABS[next].id
  await nextTick()
  buttons.value[next].focus()
}
</script>

<template>
  <div>
    <div class="tabs" role="tablist" @keydown.right.prevent="move(1)" @keydown.left.prevent="move(-1)">
      <button
        v-for="tab in TABS"
        :id="`tab-${tab.id}`"
        :key="tab.id"
        ref="buttons"
        type="button"
        role="tab"
        aria-controls="info-panel"
        :aria-selected="tab.id === current"
        :tabindex="tab.id === current ? 0 : -1"
        @click="current = tab.id"
      >
        {{ tab.label }}
      </button>
    </div>

    <div id="info-panel" class="panel" role="tabpanel" :aria-labelledby="`tab-${current}`">
      <template v-if="current === 'about'">
        <p class="text">{{ animal.description || `The shelter has not written about ${animal.name} yet.` }}</p>
        <dl class="kv">
          <dt>Sex</dt><dd>{{ SEXES[animal.sex] ?? 'Unknown' }}</dd>
          <dt>Colour</dt><dd>{{ animal.color || 'Not recorded' }}</dd>
        </dl>
        <ul v-if="animal.traits?.length" class="traits" aria-label="Traits">
          <li v-for="trait in animal.traits" :key="trait">{{ TRAITS[trait] }}</li>
        </ul>
      </template>

      <template v-else-if="current === 'health'">
        <dl class="kv">
          <dt>Vaccinated</dt><dd>{{ yesNo(animal.vaccinated) }}</dd>
          <dt>Neutered</dt><dd>{{ yesNo(animal.neutered) }}</dd>
        </dl>
        <div v-if="records.length" class="scroll">
          <table>
            <thead><tr><th>Type</th><th>Date</th><th>Note</th></tr></thead>
            <tbody>
              <tr v-for="(record, index) in records" :key="index">
                <td>{{ record.type }}</td><td>{{ formatDate(record.date) }}</td><td>{{ record.note }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-else class="muted">No medical records yet.</p>
      </template>

      <template v-else-if="current === 'requirements'">
        <dl v-if="needs" class="kv">
          <dt>Experience</dt><dd>{{ EXPERIENCE_LEVELS[needs.minExperience] ?? 'Any' }}</dd>
          <dt>Time alone</dt><dd>{{ needs.maxHoursAlone == null ? 'No limit recorded' : `Up to ${needs.maxHoursAlone} hours a day` }}</dd>
          <dt>Garden needed</dt><dd>{{ yesNo(needs.needsGarden) }}</dd>
          <dt>Home with children</dt><dd>{{ yesNo(needs.okWithChildren) }}</dd>
          <dt>Home with other pets</dt><dd>{{ yesNo(needs.okWithOtherPets) }}</dd>
        </dl>
        <p v-else class="muted">The shelter has not recorded any special requirements.</p>
      </template>

      <ShelterInfo v-else-if="animal.shelterId" :shelter-id="animal.shelterId" />
      <p v-else class="muted">No shelter is recorded.</p>
    </div>
  </div>
</template>

<style scoped>
.tabs { display: flex; gap: .25rem; border-bottom: 1px solid var(--line); margin-top: 2.2rem; overflow-x: auto; }
.tabs button { background: none; border: 0; border-bottom: 2px solid transparent; padding: .7rem 1rem; color: var(--muted); font-weight: 600; white-space: nowrap; }
.tabs button:hover { color: var(--ink); }
.tabs button[aria-selected="true"] { color: var(--accent-2); border-bottom-color: var(--accent); }
.tabs button:focus-visible { outline-offset: -3px; }
.panel { background: var(--card); border: 1px solid var(--line); border-top: 0; border-radius: 0 0 var(--r) var(--r); padding: 1.4rem; }
.panel > :last-child { margin-bottom: 0; }
.text { max-width: 42rem; margin-top: 0; font-size: 1.08rem; white-space: pre-line; }
.traits { display: flex; flex-wrap: wrap; gap: .35rem; list-style: none; margin: 0; padding: 0; }
.traits li { background: var(--paper); border: 1px solid var(--line); padding: .12rem .55rem; border-radius: 6px; font-size: .8rem; font-weight: 500; }
.scroll { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; font-size: .92rem; }
th, td { border-bottom: 1px solid var(--line); text-align: left; vertical-align: top; padding: .65rem .8rem; }
th { font-weight: 600; color: var(--muted); }
td:nth-child(2) { white-space: nowrap; }
</style>
