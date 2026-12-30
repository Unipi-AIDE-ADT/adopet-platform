<script lang="ts" setup>
import type { AnimalApi } from '#/api';

import { reactive } from 'vue';

import { Page } from '@vben/common-ui';

import {
  ElButton,
  ElCard,
  ElEmpty,
  ElInput,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus';

import { getAnimalsApi } from '#/api';
import AnimalCell from '#/components/animal-cell.vue';
import { ANIMAL_STATUS, SEXES, SIZES, SPECIES, TRAITS } from '#/constants/labels';
import { $t } from '#/locales';
import { formatAge } from '#/utils/format';
import { onPageShown } from '#/utils/on-page-shown';
import { usePagedList } from '#/utils/use-paged-list';

defineOptions({ name: 'AnimalsView' });

const filter = reactive<AnimalApi.Filter>({});

const { failed, goTo, load, loading, page, rows, size, total } =
  usePagedList<AnimalApi.Summary>(filter, (page, size) =>
    getAnimalsApi({ ...filter, page, q: filter.q?.trim() || undefined, size }),
  );

onPageShown(load);
</script>

<template>
  <Page :title="$t('page.animals.title')">
    <template #extra>
      <RouterLink v-slot="{ navigate }" custom to="/animals/new">
        <ElButton type="primary" @click="navigate">Add animal</ElButton>
      </RouterLink>
    </template>

    <ElCard shadow="never">
      <div class="mb-4 flex flex-wrap gap-3">
        <ElInput
          v-model="filter.q"
          aria-label="Search animals"
          clearable
          placeholder="Search name, breed or ID"
          style="width: 260px"
        />
        <ElSelect
          v-model="filter.species"
          aria-label="Species"
          clearable
          placeholder="All species"
          style="width: 150px"
        >
          <ElOption
            v-for="(label, code) in SPECIES"
            :key="code"
            :label="label"
            :value="code"
          />
        </ElSelect>
        <ElSelect
          v-model="filter.status"
          aria-label="Status"
          clearable
          placeholder="All statuses"
          style="width: 150px"
        >
          <ElOption
            v-for="(status, code) in ANIMAL_STATUS"
            :key="code"
            :label="status.label"
            :value="code"
          />
        </ElSelect>
      </div>

      <ElEmpty v-if="failed" description="The animals could not be loaded.">
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
      <template v-else>
        <ElTable v-loading="loading" :data="rows" row-key="id">
          <template #empty>{{ loading ? ' ' : 'No animals match.' }}</template>
          <ElTableColumn label="Animal" min-width="200">
            <template #default="{ row }">
              <RouterLink :to="`/animals/${row.id}`">
                <AnimalCell
                  :name="row.name"
                  :photo-url="row.photoUrl"
                  :text="row.id"
                />
              </RouterLink>
            </template>
          </ElTableColumn>
          <ElTableColumn label="Species and breed" min-width="180">
            <template #default="{ row }">
              {{ SPECIES[row.species] }}
              <div class="text-xs text-muted-foreground">{{ row.breed }}</div>
            </template>
          </ElTableColumn>
          <ElTableColumn label="Sex" width="100">
            <template #default="{ row }">{{ SEXES[row.sex] }}</template>
          </ElTableColumn>
          <ElTableColumn label="Age" width="110">
            <template #default="{ row }">
              {{ formatAge(row.ageMonths) }}
            </template>
          </ElTableColumn>
          <ElTableColumn label="Size" width="100">
            <template #default="{ row }">
              {{ SIZES[row.size] ?? 'Not set' }}
            </template>
          </ElTableColumn>
          <ElTableColumn label="Status" width="110">
            <template #default="{ row }">
              <ElTag :type="ANIMAL_STATUS[row.status]?.type">
                {{ ANIMAL_STATUS[row.status]?.label }}
              </ElTag>
            </template>
          </ElTableColumn>
          <ElTableColumn label="Traits" min-width="200">
            <template #default="{ row }">
              <ElTag
                v-for="trait in row.traits.slice(0, 2)"
                :key="trait"
                class="mr-1"
                type="info"
              >
                {{ TRAITS[trait] ?? trait }}
              </ElTag>
              <span v-if="row.traits.length > 2" class="text-xs">
                +{{ row.traits.length - 2 }}
              </span>
            </template>
          </ElTableColumn>
        </ElTable>
        <ElPagination
          class="mt-4"
          :current-page="page"
          layout="total, prev, pager, next"
          :page-size="size"
          :pager-count="5"
          :total="total"
          @current-change="goTo"
        />
      </template>
    </ElCard>
  </Page>
</template>
