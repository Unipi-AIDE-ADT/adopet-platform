<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import AnimalGrid from '@/shared/components/animal/AnimalGrid.vue'
import BaseButton from '@/shared/components/BaseButton.vue'
import EmptyState from '@/shared/components/EmptyState.vue'
import Pagination from '@/shared/components/Pagination.vue'
import { formatAnimalCount } from '@/shared/utils/formatters'
import { onLocationAllowed } from '@/shared/utils/location'
import AnimalFilters from './components/AnimalFilters.vue'
import FilterChips from './components/FilterChips.vue'
import ForYouRow from './components/ForYouRow.vue'
import { filtersFromQuery, filtersToParams, filtersToQuery, SORTS, withChanges } from './filters'

defineOptions({ name: 'DiscoverView' })

const route = useRoute()
const router = useRouter()
const store = useStore()

const list = computed(() => store.state.animals)
const filters = computed(() => filtersFromQuery(route.query))
const userId = computed(() => store.state.auth.user?.id)
const ranked = computed(() => filters.value.sort === 'match')
// "For you" is for looking around, not for someone who already searches for something specific.
const showForYou = computed(() => Boolean(userId.value) && !Object.keys(filtersToQuery(filters.value)).length)
const layout = ref('grid')
const notice = ref('')
const locating = ref(false)
// A distance search starts after the location is known, for example when its address is opened directly.
const waiting = computed(() => list.value.loading || (locating.value && filters.value.distance !== null))

const heading = computed(() => {
  if (ranked.value) return 'Your best matches'
  if (waiting.value) return 'Looking for animals'
  if (list.value.error && !list.value.items.length) return 'Animals'
  return formatAnimalCount(list.value.total) + (filters.value.distance ? ' near you' : '')
})

// ---- the address holds the filters: change the address, and the list follows ----

async function change(changes) {
  notice.value = ''
  // "Near me" turns on once there is a location, so it never turns itself off again.
  const turnsOn = changes.distance && filters.value.distance === null
  if (turnsOn && !list.value.place && !(await locate())) return
  router.push({ path: '/', query: filtersToQuery(withChanges(filters.value, changes)) })
}

function reset() {
  stopLocating()
  notice.value = ''
  router.push('/')
}

// ---- the user's location ----

let locateRequest = 0    // number of the newest request; answers to older ones are ignored

/** Whether there is a location. When there is none, the notice tells why. */
async function locate() {
  const request = ++locateRequest
  locating.value = true
  try {
    await store.dispatch('animals/locate')
    return request === locateRequest
  } catch (error) {
    if (request === locateRequest) notice.value = error.message
    return false
  } finally {
    if (request === locateRequest) locating.value = false
  }
}

function stopLocating() {
  locateRequest += 1
  locating.value = false
}

const leaving = new AbortController()
onMounted(() => onLocationAllowed(() => {
  notice.value = ''
}, leaving.signal))
onBeforeUnmount(() => {
  leaving.abort()
  stopLocating()
})

async function load({ force = false } = {}) {
  const wanted = filters.value
  if (ranked.value) {
    // The user's id is part of the search, so the list of one user is never reused for another.
    if (userId.value) store.dispatch('animals/search', { params: { rankedFor: userId.value }, force })
    return
  }
  if (wanted.distance && !list.value.place) {
    const found = await locate()
    if (wanted !== filters.value) return    // the filters changed while the browser was asking
    if (!found) {
      // Replaces the address, so the Back button does not ask for the location again.
      router.replace({ path: '/', query: filtersToQuery({ ...wanted, distance: null }) })
      return
    }
  }
  store.dispatch('animals/search', { params: filtersToParams(wanted, list.value.place), force })
}

watch(filters, () => {
  if (route.name === 'discover') load()
}, { immediate: true })
onMounted(() => store.dispatch('animals/loadBreeds'))

// ---- on a narrow screen the filters open as a sheet over the page ----

const narrow = window.matchMedia('(max-width: 959px)')
const isNarrow = ref(narrow.matches)
const sheetOpen = ref(false)
const sheet = ref(null)
const openButton = ref(null)
const closeButton = ref(null)

function onWidthChange(event) {
  isNarrow.value = event.matches
  sheetOpen.value = false
}

async function openSheet() {
  sheetOpen.value = true
  await nextTick()
  closeButton.value.focus()
}

async function closeSheet() {
  sheetOpen.value = false
  await nextTick()
  openButton.value.focus()
}

function onKeydown(event) {
  if (!sheetOpen.value) return
  if (event.key === 'Escape') closeSheet()
  if (event.key === 'Tab') keepFocusInSheet(event)
}

/** After the last control of the sheet comes the first one, and not the page behind it. */
function keepFocusInSheet(event) {
  const controls = [...sheet.value.querySelectorAll('button, input, select')]
    .filter((control) => !control.disabled && control.offsetParent)
  const first = controls[0]
  const last = controls.at(-1)
  if (event.shiftKey ? document.activeElement === first : document.activeElement === last) {
    event.preventDefault()
    const next = event.shiftKey ? last : first
    next.focus()
  }
}

watch(sheetOpen, (open) => {
  document.body.style.overflow = open ? 'hidden' : ''
})
onMounted(() => {
  narrow.addEventListener('change', onWidthChange)
  window.addEventListener('keydown', onKeydown)
})
onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  narrow.removeEventListener('change', onWidthChange)
  document.body.style.overflow = ''
})
</script>

<template>
  <div class="shell">
    <aside
      ref="sheet"
      class="filters"
      :class="{ open: sheetOpen }"
      :inert="isNarrow && !sheetOpen"
      :role="sheetOpen ? 'dialog' : undefined"
      :aria-modal="sheetOpen || undefined"
      aria-label="Filters"
    >
      <div class="sheet-head">
        <h2>Filters</h2>
        <button ref="closeButton" type="button" class="icon-btn" aria-label="Close filters" @click="closeSheet">
          <svg class="ico" viewBox="0 0 24 24" aria-hidden="true" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18" /></svg>
        </button>
      </div>
      <AnimalFilters
        :filters="filters"
        :breeds="list.breeds"
        :locating="locating"
        :notice="sheetOpen ? notice : ''"
        @change="change"
        @reset="reset"
      />
      <div class="sheet-actions">
        <BaseButton @click="closeSheet">{{ waiting ? 'Show animals' : `Show ${formatAnimalCount(list.total)}` }}</BaseButton>
      </div>
    </aside>
    <div v-if="sheetOpen" class="backdrop" @click="closeSheet"></div>

    <section class="results" aria-labelledby="result-title">
      <div class="results-head">
        <h1 id="result-title" aria-live="polite">{{ heading }}</h1>
        <div class="tools">
          <button ref="openButton" type="button" class="btn-line only-narrow" :aria-expanded="sheetOpen" @click="openSheet">Filters</button>
          <label class="sort">Sort by
            <select v-if="filters.distance" disabled><option>Nearest</option></select>
            <select v-else :value="filters.sort" @change="change({ sort: $event.target.value })">
              <option v-for="(sort, value) in SORTS" :key="value" :value="value">{{ sort.label }}</option>
            </select>
          </label>
          <div class="seg" role="group" aria-label="Layout">
            <button type="button" class="btn-line" :aria-pressed="layout === 'grid'" @click="layout = 'grid'">Grid</button>
            <button type="button" class="btn-line" :aria-pressed="layout === 'list'" @click="layout = 'list'">List</button>
          </div>
        </div>
      </div>

      <p v-if="notice" class="notice" role="status">{{ notice }}</p>
      <FilterChips :filters="filters" @change="change" />

      <ForYouRow v-if="showForYou" />

      <EmptyState v-if="ranked && !userId" title="Sign in to see your best matches.">
        <p>We compare your home with what each animal needs.</p>
        <BaseButton :to="{ name: 'sign-in', query: { redirect: route.fullPath } }">Sign in</BaseButton>
      </EmptyState>
      <EmptyState v-else-if="ranked && list.errorStatus === 409" title="Tell us about your home first.">
        <p>Then we can show which animals fit you best.</p>
        <BaseButton :to="{ name: 'profile-setup', query: { redirect: route.fullPath } }">Describe your home</BaseButton>
      </EmptyState>
      <EmptyState v-else-if="list.error && !list.items.length" title="The animals could not be loaded.">
        <p>{{ list.error }}</p>
        <BaseButton @click="load({ force: true })">Try again</BaseButton>
      </EmptyState>
      <EmptyState v-else-if="ranked && !waiting && !list.items.length" title="No animal fits your home right now.">
        <p>You can still look at all animals.</p>
        <BaseButton @click="reset">Show all animals</BaseButton>
      </EmptyState>
      <EmptyState v-else-if="!waiting && !list.items.length" label="Nothing found" title="No animals match these filters.">
        <p>Try a wider age range or distance, or fewer traits.</p>
        <BaseButton @click="reset">Reset all filters</BaseButton>
      </EmptyState>
      <template v-else>
        <AnimalGrid :animals="list.items" :loading="waiting" :layout="layout" />
        <Pagination
          v-if="!waiting && store.getters['animals/hasMore']"
          :shown="list.items.length"
          :total="list.total"
          :loading="list.loadingMore"
          :error="list.error"
          @more="store.dispatch('animals/loadMore')"
        />
      </template>
    </section>
  </div>
</template>

<style scoped>
.shell { display: grid; grid-template-columns: 280px minmax(0, 1fr); align-items: start; max-width: 1600px; margin: 0 auto; }
.filters { position: sticky; top: var(--top); max-height: calc(100vh - var(--top)); overflow: auto; padding: 1.5rem 1.25rem 2rem; scrollbar-width: thin; }
.sheet-head, .sheet-actions, .only-narrow { display: none; }
.results { padding: 1.5rem 1.5rem 6rem .5rem; min-width: 0; }
.results-head { display: flex; flex-wrap: wrap; gap: .9rem 1rem; align-items: center; justify-content: space-between; }
.results-head h1 { margin: 0; font-size: clamp(1.7rem, 3vw, 2.4rem); }
.tools { display: flex; flex-wrap: wrap; gap: .6rem; align-items: center; }
.sort { display: flex; align-items: center; gap: .5rem; font-size: .88rem; color: var(--muted); font-weight: 500; }
.sort select { color: var(--ink); }
.notice { border: 1px solid #b9cfee; background: var(--accent-soft); color: var(--accent-2); padding: .75rem 1rem; border-radius: var(--r-sm); margin: 1rem 0 0; font-weight: 500; }

@media (max-width: 959px) {
  .shell { grid-template-columns: minmax(0, 1fr); }
  .results { padding: 1.25rem 1.1rem 6rem; }
  .only-narrow { display: inline-flex; }
  .filters { position: fixed; inset: 6vh 0 0; z-index: 80; max-height: none; background: var(--paper); transform: translateY(100%); visibility: hidden; padding: 0 0 5.5rem; border-radius: 20px 20px 0 0; transition: transform .25s ease, visibility .25s; box-shadow: 0 -12px 40px rgba(19, 35, 63, .2); }
  .filters.open { transform: none; visibility: visible; transition: transform .25s ease; }
  .filters > form { margin: 1rem 1.1rem; }
  .sheet-head { display: flex; position: sticky; top: 0; z-index: 2; justify-content: space-between; align-items: center; padding: 1rem 1.1rem .8rem; background: var(--paper); border-bottom: 1px solid var(--line); }
  .sheet-head h2 { margin: 0; }
  .sheet-actions { display: flex; position: fixed; z-index: 2; left: 0; right: 0; bottom: 0; padding: .8rem 1.1rem calc(.8rem + env(safe-area-inset-bottom)); background: var(--card); border-top: 1px solid var(--line); }
  .sheet-actions > * { flex: 1; }
  .backdrop { position: fixed; inset: 0; z-index: 75; background: rgba(19, 35, 63, .4); }
}
@media (max-width: 420px) {
  .tools { width: 100%; }
  .sort, .sort select { flex: 1; }
}
</style>
