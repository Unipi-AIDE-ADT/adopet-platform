import type { Ref } from 'vue';

import { ref } from 'vue';

/** Data that a page loads. data is null until the first answer; later failures keep the old data. */
export function useLoader<T>(fetchData: () => Promise<T>) {
  const data = ref(null) as Ref<null | T>;
  const failed = ref(false);
  let latest = 0;

  async function load() {
    const current = ++latest;
    failed.value = false;
    try {
      const result = await fetchData();
      if (current === latest) data.value = result;
    } catch {
      // the request client has already shown why
      if (current === latest) failed.value = data.value === null;
    }
  }

  /** For another question, such as another shelter: the old data must not stay. */
  function reload() {
    data.value = null;
    return load();
  }

  return { data, failed, load, reload };
}
