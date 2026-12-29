<script lang="ts" setup>
import type { ShelterApi } from '#/api';

import { computed, onMounted, ref } from 'vue';

import { Page } from '@vben/common-ui';
import { useUserStore } from '@vben/stores';

import {
  ElButton,
  ElCard,
  ElDescriptions,
  ElDescriptionsItem,
  ElEmpty,
  ElLink,
  ElSkeleton,
  ElTag,
} from 'element-plus';

import { getShelterApi } from '#/api';
import { SPECIES } from '#/constants/labels';
import { $t } from '#/locales';

defineOptions({ name: 'MyShelterView' });

const userStore = useUserStore();
const shelter = ref<null | ShelterApi.Shelter>(null);
const failed = ref(false);

const address = computed(() => {
  const { city, country, province, street, zipCode } =
    shelter.value?.address ?? {};
  const place = [zipCode, city].filter(Boolean).join(' ');
  return [street, place, province, country].filter(Boolean).join(', ');
});

const mapUrl = computed(() => {
  const { lat, lng } = shelter.value ?? {};
  if (lat == null || lng == null) return '';
  return `https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=16/${lat}/${lng}`;
});

/** The data also holds websites without "https://". Anything else than a web address is only shown. */
const websiteUrl = computed(() => {
  const website = shelter.value?.contact?.website?.trim();
  if (!website) return '';
  const url = /^[a-z][a-z\d+.-]*:/i.test(website)
    ? website
    : `https://${website}`;
  return /^https?:\/\//i.test(url) ? url : '';
});

async function load() {
  failed.value = false;
  try {
    shelter.value = await getShelterApi(userStore.userInfo?.shelterId);
  } catch {
    failed.value = true; // the request client has already shown why
  }
}
onMounted(load);
</script>

<template>
  <Page
    description="A super admin manages these details"
    :title="shelter?.name ?? $t('page.myShelter.title')"
  >
    <ElCard shadow="never">
      <ElEmpty v-if="failed" description="Your shelter could not be loaded.">
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
      <ElSkeleton v-else-if="!shelter" :rows="6" />
      <ElDescriptions v-else :column="1" label-width="90">
        <ElDescriptionsItem label="Address">
          {{ address || 'Not set' }}
          <ElLink v-if="mapUrl" :href="mapUrl" target="_blank" type="primary">
            Open map
          </ElLink>
        </ElDescriptionsItem>
        <ElDescriptionsItem label="Capacity">
          {{ shelter.capacity }} animals
        </ElDescriptionsItem>
        <ElDescriptionsItem label="Accepts">
          <ElTag
            v-for="species in shelter.speciesAccepted"
            :key="species"
            class="mr-1"
          >
            {{ SPECIES[species] }}
          </ElTag>
        </ElDescriptionsItem>
        <ElDescriptionsItem label="Email">
          {{ shelter.contact?.email || 'Not set' }}
        </ElDescriptionsItem>
        <ElDescriptionsItem label="Phone">
          {{ shelter.contact?.phone || 'Not set' }}
        </ElDescriptionsItem>
        <ElDescriptionsItem label="Website">
          <ElLink
            v-if="websiteUrl"
            :href="websiteUrl"
            target="_blank"
            type="primary"
          >
            {{ shelter.contact?.website }}
          </ElLink>
          <template v-else>
            {{ shelter.contact?.website || 'Not set' }}
          </template>
        </ElDescriptionsItem>
      </ElDescriptions>
    </ElCard>
  </Page>
</template>
