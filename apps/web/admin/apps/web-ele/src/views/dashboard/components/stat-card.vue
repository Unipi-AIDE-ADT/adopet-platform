<script lang="ts" setup>
import { ElCard } from 'element-plus';

/** One number with its name and a line of explanation. */
defineProps<{
  note: string;
  title: string;
  value: null | number | string;
}>();
</script>

<template>
  <ElCard shadow="never">
    <div class="text-muted-foreground">{{ title }}</div>
    <div class="my-1 text-3xl font-semibold">{{ value ?? '–' }}</div>
    <div class="text-xs text-muted-foreground">{{ note }}</div>
  </ElCard>
</template>
