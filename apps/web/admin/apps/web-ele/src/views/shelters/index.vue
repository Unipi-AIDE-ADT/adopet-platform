<script lang="ts" setup>
import type { ShelterApi } from '#/api';

import { ref } from 'vue';

import { Page } from '@vben/common-ui';

import {
  ElButton,
  ElCard,
  ElEmpty,
  ElProgress,
  ElSkeleton,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus';

import { getAdminSheltersApi } from '#/api';
import { SPECIES } from '#/constants/labels';
import { $t } from '#/locales';
import { onPageShown } from '#/utils/on-page-shown';
import { useLoader } from '#/utils/use-loader';

import ShelterDialog from './components/shelter-dialog.vue';

defineOptions({ name: 'SheltersView' });

const { data: shelters, failed, load } = useLoader(getAdminSheltersApi);
const dialog = ref<InstanceType<typeof ShelterDialog>>();

onPageShown(load);

function place({ address }: ShelterApi.Shelter) {
  return [address?.city, address?.country].filter(Boolean).join(', ');
}
</script>

<template>
  <Page
    description="Changes also reach the animals and applications of a shelter"
    :title="$t('page.shelters.title')"
  >
    <template #extra>
      <ElButton type="primary" @click="dialog?.show()">Add shelter</ElButton>
    </template>

    <ElCard shadow="never">
      <ElEmpty v-if="failed" description="The shelters could not be loaded.">
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
      <ElSkeleton v-else-if="!shelters" :rows="6" />
      <ElTable v-else :data="shelters" row-key="shelter.id">
        <template #empty>No shelters yet.</template>
        <ElTableColumn label="Shelter" min-width="200">
          <template #default="{ row }">
            <b>{{ row.shelter.name }}</b>
            <div class="text-xs text-muted-foreground">
              {{ place(row.shelter) }}
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="Animals" min-width="170">
          <template #default="{ row }">
            {{ row.inShelter }} of {{ row.shelter.capacity }} places
            <ElProgress
              :aria-label="`${row.shelter.name}: places taken`"
              :percentage="Math.min(100, Math.round(row.occupancy * 100))"
              :show-text="false"
              :status="row.occupancy > 1 ? 'exception' : undefined"
            />
          </template>
        </ElTableColumn>
        <ElTableColumn label="Accepts" min-width="180">
          <template #default="{ row }">
            <ElTag
              v-for="species in row.shelter.speciesAccepted"
              :key="species"
              class="mr-1"
              type="info"
            >
              {{ SPECIES[species] }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="Staff" min-width="180">
          <template #default="{ row }">
            <span v-if="row.staff.length === 0" class="text-muted-foreground">
              Nobody yet
            </span>
            <template v-else>
              {{
                row.staff
                  .slice(0, 3)
                  .map((person: { name: string }) => person.name)
                  .join(', ')
              }}
              <template v-if="row.staff.length > 3">
                and {{ row.staff.length - 3 }} more
              </template>
            </template>
          </template>
        </ElTableColumn>
        <ElTableColumn align="right" fixed="right" label="Change" width="100">
          <template #default="{ row }">
            <ElButton
              :aria-label="`Edit ${row.shelter.name}`"
              @click="dialog?.show(row.shelter)"
            >
              Edit
            </ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
    </ElCard>
    <ShelterDialog ref="dialog" @saved="load" />
  </Page>
</template>
