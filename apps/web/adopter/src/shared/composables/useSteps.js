import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

/**
 * The current step of a wizard, kept in the address (?step=2), so the browser's back button
 * goes one step back. A step can be opened only after the ones before it.
 */
export function useSteps() {
  const route = useRoute()
  const router = useRouter()
  const reached = ref(1)

  const step = computed(() => {
    const wanted = Number(route.query.step ?? 1)
    return Number.isInteger(wanted) ? Math.min(Math.max(wanted, 1), reached.value) : 1
  })

  function open(number) {
    reached.value = Math.max(reached.value, number)
    router.push({ query: { ...route.query, step: number } })
  }

  return { step, open }
}
