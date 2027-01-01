<script lang="ts" setup>
import type { AnalyticsApi } from '#/api';

import { computed, onMounted, ref, watch } from 'vue';

import { Page } from '@vben/common-ui';
import { usePreferences } from '@vben/preferences';
import { useUserStore } from '@vben/stores';

import { ElOption, ElSelect } from 'element-plus';

import {
  getAdminSheltersApi,
  getAdoptionsPerMonthApi,
  getApprovalRatesApi,
  getLengthOfStayApi,
  getOutcomesApi,
} from '#/api';
import { SIZES, SPECIES } from '#/constants/labels';
import { Role } from '#/constants/roles';
import { $t } from '#/locales';
import { formatMonth, formatNumber } from '#/utils/format';
import { useLoader } from '#/utils/use-loader';

import {
  adoptionsChart,
  barChartHeight,
  lengthOfStayChart,
  outcomesChart,
} from './charts';
import ReportCard from './components/report-card.vue';

defineOptions({ name: 'AnalyticsView' });

const userStore = useUserStore();
const { isDark } = usePreferences();
const isAdmin = userStore.userRoles.includes(Role.ADMIN);

const months = ref(12);
const shelterId = ref<string>();
const scope = computed<AnalyticsApi.Scope>(() => ({
  role: isAdmin ? 'admin' : 'staff',
  shelterId: shelterId.value || undefined,
}));

const {
  data: shelters,
  failed: sheltersFailed,
  load: loadShelters,
} = useLoader(getAdminSheltersApi);
const {
  data: adoptions,
  failed: adoptionsFailed,
  load: loadAdoptions,
  reload: reloadAdoptions,
} = useLoader(() => getAdoptionsPerMonthApi(scope.value, months.value));
const {
  data: stays,
  failed: staysFailed,
  load: loadStays,
  reload: reloadStays,
} = useLoader(() => getLengthOfStayApi(scope.value));
const {
  data: outcomes,
  failed: outcomesFailed,
  load: loadOutcomes,
  reload: reloadOutcomes,
} = useLoader(() => getOutcomesApi(scope.value));
const {
  data: approvals,
  failed: approvalsFailed,
  load: loadApprovals,
  reload: reloadApprovals,
} = useLoader(() => getApprovalRatesApi(scope.value));

onMounted(() => {
  if (isAdmin) loadShelters();
  loadAdoptions();
  loadStays();
  loadOutcomes();
  loadApprovals();
});
watch(months, reloadAdoptions);
watch(shelterId, () => {
  reloadAdoptions();
  reloadStays();
  reloadOutcomes();
  reloadApprovals();
});

const adoptionsOption = computed(() =>
  adoptionsChart(adoptions.value?.rows ?? [], months.value, isDark.value),
);
const staysOption = computed(() =>
  lengthOfStayChart(stays.value?.rows ?? [], isDark.value),
);
const outcomesOption = computed(() =>
  outcomesChart(outcomes.value?.rows ?? [], isDark.value),
);

const adoptionColumns = [
  {
    label: 'Month',
    value: (row: AnalyticsApi.MonthlyAdoptions) => formatMonth(row.month),
  },
  {
    label: 'Species',
    value: (row: AnalyticsApi.MonthlyAdoptions) => SPECIES[row.species] ?? '',
  },
  {
    label: 'Adoptions',
    value: (row: AnalyticsApi.MonthlyAdoptions) => formatNumber(row.adoptions),
  },
];
const stayColumns = [
  {
    label: 'Species',
    value: (row: AnalyticsApi.LengthOfStay) => SPECIES[row.species] ?? '',
  },
  {
    label: 'Size',
    value: (row: AnalyticsApi.LengthOfStay) =>
      (row.size && SIZES[row.size]) || 'Not set',
  },
  {
    label: 'Average days',
    value: (row: AnalyticsApi.LengthOfStay) => row.averageDays,
  },
  {
    label: 'Finished stays',
    value: (row: AnalyticsApi.LengthOfStay) => formatNumber(row.stays),
  },
];
const outcomeColumns = [
  {
    label: 'Outcome',
    value: (row: AnalyticsApi.OutcomeCount) => row.outcome,
  },
  {
    label: 'Stays',
    value: (row: AnalyticsApi.OutcomeCount) => formatNumber(row.count),
  },
];
const approvalColumns = [
  {
    label: 'Shelter',
    value: (row: AnalyticsApi.ApprovalRate) => row.shelterName,
  },
  {
    label: 'Approved',
    value: (row: AnalyticsApi.ApprovalRate) =>
      `${Math.round(row.approvalRate * 100)}%`,
  },
  {
    label: 'Decisions',
    value: (row: AnalyticsApi.ApprovalRate) => formatNumber(row.decided),
  },
  {
    label: 'Hours to decide',
    value: (row: AnalyticsApi.ApprovalRate) =>
      row.averageHoursToDecision ?? 'Unknown',
  },
];

/** Opening the list tries again when the shelters could not be loaded. */
function onSheltersOpen(open: boolean) {
  if (open && sheltersFailed.value) loadShelters();
}
</script>

<template>
  <Page
    :description="
      isAdmin ? 'All shelters, or one' : userStore.userInfo?.shelterName
    "
    :title="$t('page.analytics.title')"
  >
    <div class="mb-4 flex flex-wrap gap-3">
      <ElSelect
        v-if="isAdmin"
        v-model="shelterId"
        aria-label="Shelter"
        clearable
        filterable
        placeholder="All shelters"
        style="width: 260px"
        @visible-change="onSheltersOpen"
      >
        <ElOption
          v-for="{ shelter } in shelters ?? []"
          :key="shelter.id"
          :label="shelter.name"
          :value="shelter.id"
        />
      </ElSelect>
      <ElSelect
        v-model="months"
        aria-label="Period of the adoptions chart"
        style="width: 200px"
      >
        <ElOption
          v-for="count in [12, 24, 36]"
          :key="count"
          :label="`Adoptions: ${count} months`"
          :value="count"
        />
      </ElSelect>
    </div>

    <div class="grid gap-4 xl:grid-cols-2">
      <ReportCard
        class="xl:col-span-2"
        :columns="adoptionColumns"
        :failed="adoptionsFailed"
        note="By species."
        :option="adoptionsOption"
        :report="adoptions"
        title="Adoptions per month"
        @retry="loadAdoptions"
      />
      <ReportCard
        :columns="stayColumns"
        :failed="staysFailed"
        :height="barChartHeight(stays?.rows.length ?? 0)"
        note="From intake to outcome, by species and size."
        :option="staysOption"
        :report="stays"
        title="Average length of stay"
        @retry="loadStays"
      />
      <ReportCard
        :columns="outcomeColumns"
        :failed="outcomesFailed"
        :height="barChartHeight(outcomes?.rows.length ?? 0)"
        note="How stays ended."
        :option="outcomesOption"
        :report="outcomes"
        title="Outcomes"
        @retry="loadOutcomes"
      />
      <ReportCard
        class="xl:col-span-2"
        :columns="approvalColumns"
        :failed="approvalsFailed"
        note="Approved applications out of all decisions."
        :report="approvals"
        title="Application decisions"
        @retry="loadApprovals"
      />
    </div>
  </Page>
</template>
