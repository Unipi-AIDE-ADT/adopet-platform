import { nextTick, onActivated, onMounted } from 'vue';

/**
 * For pages with keepAlive: they stay in memory while other tabs are open.
 * Runs load when the page opens and each time the user comes back to it.
 */
export function onPageShown(load: () => unknown) {
  let opening = false;
  onMounted(async () => {
    opening = true;
    load();
    await nextTick();
    opening = false;
  });
  // Vue also calls this right after a page opens: do not load twice.
  onActivated(() => {
    if (!opening) load();
  });
}
