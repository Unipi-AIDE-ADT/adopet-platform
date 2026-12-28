<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { useStore } from 'vuex'

defineProps({
  match: { type: Object, default: null },    // { score, excluded, reason, parts }, or null
  name: { type: String, required: true },
})

const route = useRoute()
const store = useStore()
const isSignedIn = computed(() => store.getters['auth/isSignedIn'])
</script>

<template>
  <div class="match">
    <template v-if="!match">
      <p class="score">No match yet</p>
      <p v-if="isSignedIn" class="muted">
        <RouterLink :to="{ name: 'profile-setup', query: { redirect: route.fullPath } }">Describe your home</RouterLink>
        to see how well {{ name }} fits.
      </p>
      <p v-else class="muted">
        <RouterLink :to="{ name: 'sign-in', query: { redirect: route.fullPath } }">Sign in</RouterLink>
        to see how well {{ name }} fits your home.
      </p>
    </template>

    <template v-else-if="match.excluded">
      <p class="score">Not a match</p>
      <p class="callout">{{ match.reason }}</p>
    </template>

    <template v-else>
      <p class="score">{{ match.score }}% match</p>
      <ul>
        <li v-for="part in match.parts" :key="part.label">
          <span>{{ part.label }}</span>
          <span class="meter" aria-hidden="true"><span :style="{ width: `${(part.points / part.max) * 100}%` }"></span></span>
          <span class="points">{{ part.points }}<span class="of"> of {{ part.max }}</span></span>
        </li>
      </ul>
    </template>
  </div>
</template>

<style scoped>
.score { font-family: var(--serif); font-weight: 560; font-size: 2rem; line-height: 1.1; margin: 1rem 0 .5rem; }
.match .muted { margin: 0; }
ul { display: grid; gap: .55rem; margin: .9rem 0 0; padding: 0; list-style: none; }
li { display: grid; grid-template-columns: 9rem 1fr 4rem; gap: .6rem; align-items: center; font-size: .88rem; font-weight: 500; }
.meter { height: .5rem; background: var(--paper-2); border-radius: 999px; overflow: hidden; }
.meter > span { display: block; height: 100%; background: var(--accent); border-radius: 999px; }
.points { text-align: right; font-variant-numeric: tabular-nums; }
.of { color: var(--muted); font-weight: 400; }
.callout { margin: 0; padding: .75rem .9rem; border: 1px solid #f2d3a6; border-radius: var(--r-sm); background: #fff5e8; color: var(--warn); font-size: .9rem; }

@media (max-width: 400px) {
  li { grid-template-columns: 1fr auto; row-gap: .25rem; }
  .meter { grid-row: 2; grid-column: 1 / -1; }
}
</style>
