<script setup>
import { computed, nextTick, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useStore } from 'vuex'
import AnimalPhoto from '@/shared/components/animal/AnimalPhoto.vue'
import BaseButton from '@/shared/components/BaseButton.vue'
import { SPECIES } from '@/shared/utils/constants'
import StatusTimeline from './StatusTimeline.vue'

const props = defineProps({
  application: { type: Object, required: true },
})
const store = useStore()

const animal = computed(() => props.application.animal)
const shelter = computed(() => [props.application.shelter.name, props.application.shelter.city].filter(Boolean).join(' · '))
const kind = computed(() => [SPECIES[animal.value.species], animal.value.breed].filter(Boolean).join(' · '))

// ---- withdrawing cannot be undone, so it takes a second click ----

const asking = ref(false)
const sending = ref(false)
const error = ref('')
const name = ref(null)
const keepButton = ref(null)
const withdrawButton = ref(null)

async function ask() {
  asking.value = true
  error.value = ''
  await nextTick()
  keepButton.value.$el.focus()
}

async function keep() {
  asking.value = false
  await nextTick()
  withdrawButton.value.$el.focus()
}

async function withdraw() {
  sending.value = true
  try {
    await store.dispatch('applications/withdraw', props.application.id)
  } catch (e) {
    error.value = e.message
    // 409: the shelter has decided in the meantime, so show what it decided.
    if (e.status === 409) await store.dispatch('applications/load').catch(() => {})
  } finally {
    sending.value = false
    asking.value = false
    name.value.focus()
  }
}
</script>

<template>
  <article>
    <AnimalPhoto class="photo" :src="animal.photoUrl" ratio="1 / 1" />
    <div>
      <p class="smallcaps">{{ kind }}</p>
      <h2 ref="name" tabindex="-1"><RouterLink :to="`/animals/${animal.id}`">{{ animal.name }}</RouterLink></h2>
      <p class="shelter">{{ shelter }}</p>

      <StatusTimeline :application="application" />

      <template v-if="application.staffNote">
        <h3>Note from the shelter</h3>
        <p class="text">{{ application.staffNote }}</p>
      </template>
      <h3>Your message</h3>
      <p class="text">{{ application.message || 'You did not write a message.' }}</p>

      <p v-if="error" class="field-error" role="alert">{{ error }}</p>
      <template v-if="application.status === 'PENDING'">
        <div v-if="asking" class="confirm" role="group" :aria-label="`Withdraw your application for ${animal.name}`">
          <p>Withdraw your application for {{ animal.name }}? You can't undo this.</p>
          <div class="row-actions">
            <BaseButton ref="keepButton" variant="line" :disabled="sending" @click="keep">Keep it</BaseButton>
            <BaseButton :loading="sending" @click="withdraw">Yes, withdraw</BaseButton>
          </div>
        </div>
        <BaseButton v-else ref="withdrawButton" class="withdraw" variant="line" @click="ask">Withdraw application</BaseButton>
      </template>
    </div>
  </article>
</template>

<style scoped>
article { display: grid; grid-template-columns: 132px minmax(0, 1fr); gap: 1.4rem; padding: 1.25rem; background: var(--card); border: 1px solid var(--line); border-radius: var(--r); }
.smallcaps, .shelter { margin: 0; }
.shelter { color: var(--muted); font-size: .92rem; }
h2 { margin: .1rem 0 .2rem; font-size: 1.9rem; line-height: 1.05; overflow-wrap: anywhere; }
h2:focus { outline: none; }
h2 a { color: inherit; text-decoration: none; }
h2 a:hover { color: var(--accent); }
h3 { margin: 1.1rem 0 .3rem; font-size: 1.1rem; }
.text { margin: 0; white-space: pre-line; overflow-wrap: anywhere; }
.withdraw { margin-top: 1.2rem; }
.confirm { margin-top: 1.2rem; padding: .9rem 1rem; border: 1px solid #f2d3a6; border-radius: var(--r-sm); background: #fff5e8; }
.confirm p { margin: 0; font-weight: 500; }

@media (max-width: 720px) {
  article { grid-template-columns: minmax(0, 1fr); gap: .9rem; }
  .photo { max-width: 110px; }
}
</style>
