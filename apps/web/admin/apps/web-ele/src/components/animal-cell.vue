<script lang="ts" setup>
import { IconifyIcon } from '@vben/icons';

import { ElAvatar } from 'element-plus';

/** A small photo with the animal's name and one line of text. */
defineProps<{
  name: null | string;
  photoUrl: null | string;
  text: string;
}>();
</script>

<template>
  <div class="flex min-w-0 items-center gap-3">
    <ElAvatar
      alt=""
      class="shrink-0"
      fit="cover"
      shape="square"
      :size="40"
      :src="photoUrl ?? undefined"
    >
      <IconifyIcon icon="lucide:paw-print" />
    </ElAvatar>
    <div class="min-w-0 leading-5">
      <div class="truncate font-semibold text-foreground">
        {{ name || 'Unnamed' }}
      </div>
      <div class="truncate text-xs text-muted-foreground">{{ text }}</div>
    </div>
  </div>
</template>
