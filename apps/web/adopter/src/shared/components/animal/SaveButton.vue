<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'

const props = defineProps({
  id: { type: String, required: true },
  name: { type: String, required: true },
  withText: Boolean,    // a normal button instead of the round heart
})

const route = useRoute()
const router = useRouter()
const store = useStore()

const saved = computed(() => store.getters['favorites/isSaved'](props.id))
const text = computed(() => (saved.value ? 'Saved' : 'Save'))
// From the store, because the same animal can have a second heart on the page.
const sending = computed(() => store.getters['favorites/isSending'](props.id))
const error = ref('')

async function toggle() {
  if (!store.getters['auth/isSignedIn']) {
    router.push({ name: 'sign-in', query: { redirect: route.fullPath } })
    return
  }
  if (sending.value) return
  error.value = ''
  try {
    await store.dispatch('favorites/toggle', props.id)
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <div class="save">
    <button
      type="button"
      :class="[withText ? 'btn-line' : 'heart', { saved }]"
      :aria-pressed="withText ? undefined : saved"
      :aria-label="withText ? `${text}: ${name}` : `Save ${name}`"
      :aria-disabled="sending"
      @click="toggle"
    >
      <svg viewBox="0 0 24 24" aria-hidden="true" stroke="currentColor" stroke-width="1.75" stroke-linejoin="round">
        <path d="M12 19s-7-4.4-7-9a4 4 0 0 1 7-2 4 4 0 0 1 7 2c0 4.6-7 9-7 9z" />
      </svg>
      <template v-if="withText">{{ text }}</template>
    </button>
    <p v-if="error" class="problem" role="alert">{{ error }}</p>
  </div>
</template>

<style scoped>
.save { position: relative; width: fit-content; }
svg { width: 18px; height: 18px; fill: none; }
.saved svg { fill: currentColor; }
.btn-line { display: inline-flex; align-items: center; gap: .45rem; }
.btn-line.saved { background: var(--accent-soft); color: var(--accent-2); border-color: var(--accent); }
.heart { width: 2.4rem; height: 2.4rem; border-radius: 50%; display: grid; place-items: center; padding: 0; background: rgba(255, 255, 255, .95); border: 0; color: var(--ink); box-shadow: 0 1px 3px rgba(19, 35, 63, .15); }
.heart:hover { color: var(--accent); }
.heart.saved { background: var(--accent); color: #fff; }
button[aria-disabled="true"] { cursor: progress; }
button[aria-disabled="true"] svg { opacity: .45; }
.problem { position: absolute; top: calc(100% + .4rem); right: 0; z-index: 3; width: max-content; max-width: 11rem; margin: 0; padding: .5rem .7rem; border: 1px solid #f2d3a6; border-radius: var(--r-sm); background: #fff5e8; color: var(--warn); font-size: .82rem; }
.btn-line ~ .problem { right: auto; left: 0; }
</style>
