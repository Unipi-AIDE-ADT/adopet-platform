<script setup>
import { computed } from 'vue'
import ExperienceField from '@/shared/components/form/ExperienceField.vue'
import HoursField from '@/shared/components/form/HoursField.vue'

const props = defineProps({
  animal: { type: Object, required: true },
})
const profile = defineModel('profile', { type: Object, required: true })

const limit = computed(() => props.animal.requirements?.maxHoursAlone ?? null)
const tooLong = computed(() => limit.value !== null && profile.value.hoursAwayDaily > limit.value)
</script>

<template>
  <p class="muted">How much care you can give, compared with what {{ animal.name }} needs.</p>
  <ExperienceField v-model="profile.experience" />
  <div class="hours"><HoursField v-model="profile.hoursAwayDaily" /></div>
  <p v-if="limit !== null" class="note" :class="{ warning: tooLong }" role="status">
    <template v-if="tooLong">
      {{ animal.name }} should not be alone for more than {{ limit }} hours a day. You can still apply. Tell the
      shelter in the next step who is there while you are away.
    </template>
    <template v-else>{{ animal.name }} can be alone for up to {{ limit }} hours a day, so this works.</template>
  </p>
</template>

<style scoped>
.hours { margin-top: 1.4rem; }
.note { margin: 0; padding: .75rem .9rem; border: 1px solid #b9dfc9; border-radius: var(--r-sm); background: #edf8f1; color: var(--ok); font-size: .92rem; }
.note.warning { border-color: #f2d3a6; background: #fff5e8; color: var(--warn); }
</style>
