<script lang="ts" setup>
import type { AnimalApi } from '#/api';

import { useRouter } from 'vue-router';

import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

import AnimalForm from './components/animal-form.vue';

defineOptions({ name: 'AnimalNewView' });

const router = useRouter();

function open(animal: AnimalApi.Detail) {
  router.replace(`/animals/${animal.id}`);
}
</script>

<template>
  <Page
    description="A new animal is available for adoption right away"
    :title="$t('page.animals.new')"
  >
    <AnimalForm @saved="open" />
  </Page>
</template>
