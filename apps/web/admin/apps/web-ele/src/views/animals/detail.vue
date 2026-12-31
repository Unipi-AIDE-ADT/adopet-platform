<script lang="ts" setup>
import type { AnimalApi } from '#/api';

import { onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';

import { Page } from '@vben/common-ui';
import { useTabs } from '@vben/hooks';

import { ElButton, ElCard, ElEmpty, ElSkeleton, ElTag } from 'element-plus';

import { getAnimalApi } from '#/api';
import { ANIMAL_STATUS } from '#/constants/labels';
import { $t } from '#/locales';

import AnimalForm from './components/animal-form.vue';
import AnimalMedical from './components/animal-medical.vue';
import AnimalPhotos from './components/animal-photos.vue';
import AnimalStays from './components/animal-stays.vue';

defineOptions({ name: 'AnimalDetailView' });

const id = String(useRoute().params.id);
const { setTabTitle } = useTabs();
const animal = ref<AnimalApi.Detail | null>(null);
const failed = ref(false);

function show(newAnimal: AnimalApi.Detail) {
  animal.value = newAnimal;
  setTabTitle(newAnimal.name || 'Unnamed');
}

async function load() {
  try {
    show(await getAnimalApi(id));
    failed.value = false;
  } catch {
    failed.value = !animal.value;
  }
}
onMounted(load);
</script>

<template>
  <Page>
    <template #title>
      <div class="flex items-center gap-3">
        <h1 class="text-lg font-semibold">
          {{ animal ? animal.name || 'Unnamed' : $t('page.animals.detail') }}
        </h1>
        <ElTag v-if="animal" :type="ANIMAL_STATUS[animal.status]?.type">
          {{ ANIMAL_STATUS[animal.status]?.label }}
        </ElTag>
      </div>
    </template>
    <template #description>
      <p class="text-muted-foreground">{{ id }}</p>
    </template>

    <ElCard v-if="!animal" shadow="never">
      <ElEmpty v-if="failed" description="This animal could not be loaded.">
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
      <ElSkeleton v-else :rows="8" />
    </ElCard>
    <template v-else>
      <AnimalForm :animal="animal" @discard="load" @saved="show" />
      <AnimalPhotos :animal="animal" class="mt-4" @changed="show" />
      <AnimalMedical :animal="animal" class="mt-4" @changed="show" />
      <AnimalStays :animal="animal" class="mt-4" @changed="show" />
    </template>
  </Page>
</template>
