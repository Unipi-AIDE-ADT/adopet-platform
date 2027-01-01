<script lang="ts" setup generic="T">
import { ElButton, ElCard, ElSkeleton } from 'element-plus';

/** A card with a short list. items is null while loading. */
defineProps<{
  empty: string;
  failed: boolean;
  items: null | T[];
  title: string;
}>();
defineEmits<{ retry: [] }>();
defineSlots<{ default(props: { item: T }): any; extra(): any }>();
</script>

<template>
  <ElCard shadow="never">
    <template #header>
      <div class="flex items-center justify-between">
        <span>{{ title }}</span>
        <slot name="extra"></slot>
      </div>
    </template>
    <p v-if="failed" class="text-muted-foreground">
      This list could not be loaded.
      <ElButton link type="primary" @click="$emit('retry')">
        Try again
      </ElButton>
    </p>
    <ElSkeleton v-else-if="!items" :rows="4" />
    <p v-else-if="items.length === 0" class="text-muted-foreground">
      {{ empty }}
    </p>
    <ul v-else class="divide-y divide-border">
      <li
        v-for="(item, index) in items"
        :key="index"
        class="flex items-center justify-between gap-3 py-2 first:pt-0 last:pb-0"
      >
        <slot :item="item"></slot>
      </li>
    </ul>
  </ElCard>
</template>
