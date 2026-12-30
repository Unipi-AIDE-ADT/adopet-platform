import type { Ref } from 'vue';

import type { PageResult } from '#/api';

import { ref, watch } from 'vue';

import { useDebounceFn } from '@vueuse/core';

/**
 * A table with pages and filters. Changing a filter goes back to page 1 and loads again,
 * shortly after the last key was pressed. Pages count from 1 here and from 0 in the API.
 */
export function usePagedList<T>(
  filter: object,
  fetchPage: (page: number, size: number) => Promise<PageResult<T>>,
) {
  const rows = ref([]) as Ref<T[]>;
  const total = ref(0);
  const page = ref(1);
  const size = 20;
  const loading = ref(true);
  const failed = ref(false);
  let latest = 0;

  async function load() {
    const current = ++latest;
    loading.value = true;
    try {
      const result = await fetchPage(page.value - 1, size);
      if (current !== latest) return; // the user has already asked for something else
      rows.value = result.content;
      total.value = result.totalElements;
      failed.value = false;
    } catch {
      if (current === latest) failed.value = true;
    } finally {
      if (current === latest) loading.value = false;
    }
  }

  const search = useDebounceFn(() => {
    page.value = 1;
    return load();
  }, 300);
  watch(filter, search, { deep: true });

  function goTo(newPage: number) {
    page.value = newPage;
    return load();
  }

  return { failed, goTo, load, loading, page, rows, size, total };
}
