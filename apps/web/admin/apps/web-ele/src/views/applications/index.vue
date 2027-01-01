<script lang="ts" setup>
import type { ApplicationApi } from '#/api';

import { computed, ref } from 'vue';

import { Page } from '@vben/common-ui';

import {
  ElButton,
  ElCard,
  ElEmpty,
  ElSkeleton,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus';

import { getQueueApi } from '#/api';
import AnimalCell from '#/components/animal-cell.vue';
import { $t } from '#/locales';
import { formatAgo, formatDate } from '#/utils/format';
import { onPageShown } from '#/utils/on-page-shown';

defineOptions({ name: 'ApplicationsView' });

const queue = ref<ApplicationApi.QueueItem[] | null>(null);
const failed = ref(false);

const summary = computed(() => {
  if (!queue.value) return '';
  const overdue = queue.value.filter((item) => item.overdue).length;
  return `${queue.value.length} waiting, ${overdue} for more than 48 hours`;
});

async function load() {
  try {
    queue.value = await getQueueApi();
    failed.value = false;
  } catch {
    failed.value = !queue.value;
  }
}
onPageShown(load);
</script>

<template>
  <Page :description="summary" :title="$t('page.applications.title')">
    <ElCard shadow="never">
      <ElEmpty
        v-if="failed"
        description="The applications could not be loaded."
      >
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
      <ElSkeleton v-else-if="!queue" :rows="6" />
      <ElTable v-else :data="queue" row-key="id">
        <template #empty>No applications are waiting.</template>
        <ElTableColumn label="Animal" min-width="200">
          <template #default="{ row }">
            <AnimalCell
              :name="row.animal.name"
              :photo-url="row.animal.photoUrl"
              :text="row.animal.breed"
            />
          </template>
        </ElTableColumn>
        <ElTableColumn label="Adopter" min-width="150" prop="adopterName" />
        <ElTableColumn label="Sent" min-width="140">
          <template #default="{ row }">
            {{ formatAgo(row.createdAt) }}
            <div class="text-xs text-muted-foreground">
              {{ formatDate(row.createdAt) }}
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="Attention" min-width="190">
          <template #default="{ row }">
            <ElTag v-if="row.overdue" class="mr-1" type="danger">
              Over 48 h
            </ElTag>
            <ElTag v-if="row.beingReviewed" type="info">With a colleague</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn align="right" fixed="right" label="Decision" width="110">
          <template #default="{ row }">
            <RouterLink
              v-slot="{ navigate }"
              custom
              :to="`/applications/${row.id}`"
            >
              <ElButton
                :aria-label="`Review the application of ${row.adopterName}`"
                :disabled="row.beingReviewed"
                @click="navigate"
              >
                Review
              </ElButton>
            </RouterLink>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
  </Page>
</template>
