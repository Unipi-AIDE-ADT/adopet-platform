<script setup>
import { computed } from 'vue'
import { APPLICATION_STATUS } from '@/shared/utils/constants'
import { formatDate } from '@/shared/utils/formatters'

const props = defineProps({
  application: { type: Object, required: true },
})

const steps = computed(() => {
  const { status, createdAt, decidedAt } = props.application
  const sent = { title: 'Sent', text: formatDate(createdAt), state: 'done' }
  const end = { title: APPLICATION_STATUS[status], text: formatDate(decidedAt), state: 'done' }

  if (status === 'PENDING') {
    return [sent, { title: 'Shelter review', text: 'In progress', state: 'now' }, { title: 'Decision', text: 'Waiting', state: '' }]
  }
  if (status === 'WITHDRAWN') return [sent, end]
  return [sent, { title: 'Shelter review', text: 'Done', state: 'done' }, end]
})
</script>

<template>
  <ol>
    <li v-for="step in steps" :key="step.title" :class="step.state" :aria-current="step.state === 'now' ? 'step' : undefined">
      <strong>{{ step.title }}</strong>
      <span>{{ step.text }}</span>
    </li>
  </ol>
</template>

<style scoped>
ol { display: flex; margin: 1.1rem 0 .4rem; padding: 0; list-style: none; }
li { flex: 1; position: relative; padding: 2rem .5rem 0 0; font-size: .84rem; color: var(--muted); }
li::before { content: ""; position: absolute; top: .6rem; left: 0; right: 0; height: 3px; background: var(--line); }
li:last-child::before { display: none; }
li::after { content: ""; position: absolute; top: 0; left: 0; width: 1.4rem; height: 1.4rem; border-radius: 50%; background: var(--card); border: 2px solid var(--line-2); }
strong { display: block; font-weight: 600; font-size: .92rem; }
.done, .now { color: var(--ink); }
.done::before { background: var(--accent); }
.done::after { background: var(--accent) var(--tick) no-repeat center / 70%; border-color: var(--accent); }
.now::after { border-color: var(--accent); box-shadow: 0 0 0 4px var(--accent-soft); }
</style>
