<script lang="ts" setup generic="T extends object">
import type { EchartsUIType } from '@vben/plugins/echarts';

import type { AnalyticsApi } from '#/api';

import { nextTick, ref, watch } from 'vue';

import { EchartsUI, useEcharts } from '@vben/plugins/echarts';

import {
  ElButton,
  ElCard,
  ElSkeleton,
  ElTable,
  ElTableColumn,
} from 'element-plus';

type ChartOption = Parameters<
  ReturnType<typeof useEcharts>['renderEcharts']
>[0];

/**
 * A report as a chart, or as a table with the exact numbers.
 * Without an option there is only the table.
 */
const props = defineProps<{
  columns: { label: string; value: (row: T) => number | string }[];
  failed: boolean;
  height?: number;
  note: string;
  option?: ChartOption;
  report: AnalyticsApi.Report<T> | null;
  title: string;
}>();
defineEmits<{ retry: [] }>();

const asTable = ref(!props.option);
const chartRef = ref<EchartsUIType>();
const { renderEcharts } = useEcharts(chartRef);

watch(
  [() => props.option, () => props.report, asTable],
  async () => {
    if (!props.option || !props.report?.rows.length || asTable.value) return;
    await nextTick(); // the chart's place appears first
    await renderEcharts(props.option);
  },
  { immediate: true },
);

function formatTime(date: string) {
  return new Date(date).toLocaleString('en-GB', {
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    month: 'short',
  });
}
</script>

<template>
  <ElCard shadow="never">
    <template #header>
      <div class="flex items-start justify-between gap-3">
        <div>
          <h2>{{ title }}</h2>
          <p class="text-xs text-muted-foreground">
            {{ note
            }}<template v-if="report">
              Updated {{ formatTime(report.computedAt) }}.
            </template>
          </p>
        </div>
        <ElButton
          v-if="option && report?.rows.length"
          :aria-label="`${title}: show as ${asTable ? 'chart' : 'table'}`"
          @click="asTable = !asTable"
        >
          {{ asTable ? 'Chart' : 'Table' }}
        </ElButton>
      </div>
    </template>

    <p v-if="failed" class="text-muted-foreground">
      This report could not be loaded.
      <ElButton link type="primary" @click="$emit('retry')">
        Try again
      </ElButton>
    </p>
    <ElSkeleton v-else-if="!report" :rows="6" />
    <p v-else-if="report.rows.length === 0" class="text-muted-foreground">
      No data for this selection yet.
    </p>
    <ElTable v-else-if="asTable" :data="report.rows" max-height="360">
      <ElTableColumn
        v-for="column in columns"
        :key="column.label"
        :label="column.label"
        min-width="110"
      >
        <template #default="{ row }">{{ column.value(row) }}</template>
      </ElTableColumn>
    </ElTable>
    <EchartsUI
      v-else
      ref="chartRef"
      :aria-label="`Chart: ${title}. Use the button Table for the numbers.`"
      :height="`${height ?? 320}px`"
      role="img"
    />
  </ElCard>
</template>
