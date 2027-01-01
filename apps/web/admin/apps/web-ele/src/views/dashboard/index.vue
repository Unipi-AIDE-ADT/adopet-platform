<script lang="ts" setup>
import type { DashboardApi } from '#/api';

import { computed } from 'vue';

import { Page } from '@vben/common-ui';
import { useUserStore } from '@vben/stores';

import { ElButton, ElCard, ElSkeleton, ElTag } from 'element-plus';

import {
  getDashboardApi,
  getIncompleteListingsApi,
  getOverlookedAnimalsApi,
  getQueueApi,
} from '#/api';
import AnimalCell from '#/components/animal-cell.vue';
import { $t } from '#/locales';
import { formatAgo, plural } from '#/utils/format';
import { onPageShown } from '#/utils/on-page-shown';
import { useLoader } from '#/utils/use-loader';

import ListCard from './components/list-card.vue';
import StatCard from './components/stat-card.vue';

defineOptions({ name: 'DashboardView' });

const LIST_LENGTH = 5;
const userStore = useUserStore();

// Each part loads on its own: a slow or failing one does not hold up the others.
const {
  data: figures,
  failed: figuresFailed,
  load: loadFigures,
} = useLoader(getDashboardApi);
const {
  data: queue,
  failed: queueFailed,
  load: loadQueue,
} = useLoader(getQueueApi);
const {
  data: incomplete,
  failed: incompleteFailed,
  load: loadIncomplete,
} = useLoader(() => getIncompleteListingsApi(LIST_LENGTH));
const {
  data: overlooked,
  failed: overlookedFailed,
  load: loadOverlooked,
} = useLoader(() => getOverlookedAnimalsApi(LIST_LENGTH));

onPageShown(() => {
  loadFigures();
  loadQueue();
  loadIncomplete();
  loadOverlooked();
});

const overdue = computed(
  () => queue.value?.filter((item) => item.overdue).length ?? null,
);
const oldest = computed(() => queue.value?.slice(0, LIST_LENGTH) ?? null);

const statuses = computed(() => {
  const { value } = figures;
  if (!value) return [];
  const rows = [
    { color: 'bg-green-600', count: value.availableAnimals, label: 'Available' },
    { color: 'bg-amber-500', count: value.reservedAnimals, label: 'Reserved' },
    { color: 'bg-blue-600', count: value.adoptedAnimals, label: 'Adopted' },
    { color: 'bg-gray-400', count: value.closedAnimals, label: 'Closed' },
  ];
  const largest = Math.max(1, ...rows.map((row) => row.count));
  return rows.map((row) => ({ ...row, width: (row.count / largest) * 100 }));
});

function missing(listing: DashboardApi.IncompleteListing) {
  const parts = [
    listing.photoMissing && 'photo',
    listing.descriptionMissing && 'description',
  ];
  return `Missing: ${parts.filter(Boolean).join(' and ')}`;
}

function interest({ daysInShelter, favorites }: DashboardApi.OverlookedAnimal) {
  const saved = favorites === 0 ? 'Nobody' : plural(favorites, 'adopter');
  const days =
    daysInShelter === null ? '' : `, here for ${plural(daysInShelter, 'day')}`;
  return `Saved by ${saved.toLowerCase()}${days}`;
}
</script>

<template>
  <Page
    :description="userStore.userInfo?.shelterName"
    :title="$t('page.dashboard.title')"
  >
    <ElCard v-if="figuresFailed" shadow="never">
      The numbers could not be loaded.
      <ElButton link type="primary" @click="loadFigures">Try again</ElButton>
    </ElCard>
    <ElCard v-else-if="!figures" shadow="never">
      <ElSkeleton :rows="2" />
    </ElCard>
    <div v-else class="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <StatCard
        :note="`${figures.reservedAnimals} reserved. ${Math.round(figures.occupancy * 100)}% of ${figures.capacity} places taken`"
        title="Available animals"
        :value="figures.availableAnimals"
      />
      <StatCard
        note="Waiting for a decision"
        title="Applications"
        :value="figures.pendingApplications"
      />
      <StatCard
        :note="overdue ? 'Review these first' : 'Applications that wait too long'"
        title="Waiting over 48 hours"
        :value="overdue"
      />
      <StatCard
        :note="
          figures.averageStayDays === null
            ? 'No finished stays yet'
            : `Animals stay ${figures.averageStayDays} days on average`
        "
        title="Adoptions this month"
        :value="figures.adoptionsThisMonth"
      />
    </div>

    <div class="mt-4 grid gap-4 xl:grid-cols-2">
      <ListCard
        v-slot="{ item }"
        empty="No applications are waiting."
        :failed="queueFailed"
        :items="oldest"
        title="Longest waiting applications"
        @retry="loadQueue"
      >
        <AnimalCell
          :name="item.animal.name"
          :photo-url="item.animal.photoUrl"
          :text="`${item.adopterName}, ${formatAgo(item.createdAt).toLowerCase()}`"
        />
        <div class="flex shrink-0 items-center gap-3">
          <ElTag v-if="item.overdue" type="danger">Over 48 h</ElTag>
          <ElTag v-if="item.beingReviewed" type="info">With a colleague</ElTag>
          <RouterLink
            v-else
            :aria-label="`Review the application of ${item.adopterName}`"
            class="text-primary"
            :to="`/applications/${item.id}`"
          >
            Review
          </RouterLink>
        </div>
      </ListCard>

      <ListCard
        v-slot="{ item }"
        empty="Every available animal has a photo and a description."
        :failed="incompleteFailed"
        :items="incomplete"
        :title="
          figures
            ? `Incomplete listings (${figures.incompleteListings})`
            : 'Incomplete listings'
        "
        @retry="loadIncomplete"
      >
        <AnimalCell
          :name="item.animal.name"
          :photo-url="item.animal.photoUrl"
          :text="missing(item)"
        />
        <RouterLink
          :aria-label="`Complete ${item.animal.name || 'this animal'}`"
          class="shrink-0 text-primary"
          :to="`/animals/${item.animal.id}`"
        >
          Complete
        </RouterLink>
      </ListCard>

      <ListCard
        v-slot="{ item }"
        empty="No available animals."
        :failed="overlookedFailed"
        :items="overlooked"
        title="Overlooked animals"
        @retry="loadOverlooked"
      >
        <AnimalCell
          :name="item.animal.name"
          :photo-url="item.animal.photoUrl"
          :text="interest(item)"
        />
        <RouterLink
          :aria-label="`Open ${item.animal.name || 'this animal'}`"
          class="shrink-0 text-primary"
          :to="`/animals/${item.animal.id}`"
        >
          Open
        </RouterLink>
      </ListCard>

      <ElCard v-if="figures" header="Animals by status" shadow="never">
        <dl class="space-y-3">
          <div
            v-for="row in statuses"
            :key="row.label"
            class="flex items-center gap-3"
          >
            <dt class="w-20 text-muted-foreground">{{ row.label }}</dt>
            <dd class="flex flex-1 items-center gap-3">
              <div class="h-3 flex-1">
                <div
                  class="h-full rounded-r"
                  :class="row.color"
                  :style="{ width: `${row.width}%` }"
                ></div>
              </div>
              <span class="w-12 text-right tabular-nums">{{ row.count }}</span>
            </dd>
          </div>
        </dl>
      </ElCard>
    </div>
  </Page>
</template>
