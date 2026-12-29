<script lang="ts" setup>
import { computed } from 'vue';

import { Page } from '@vben/common-ui';
import { useUserStore } from '@vben/stores';

import { ElCard, ElDescriptions, ElDescriptionsItem } from 'element-plus';

import { $t } from '#/locales';

defineOptions({ name: 'ProfileView' });

const userStore = useUserStore();
const user = computed(() => userStore.userInfo);
</script>

<template>
  <Page
    description="A super admin can change your role or shelter"
    :title="$t('page.auth.profile')"
  >
    <ElCard v-if="user" shadow="never">
      <ElDescriptions :column="1" label-width="90">
        <ElDescriptionsItem label="Name">{{ user.realName }}</ElDescriptionsItem>
        <ElDescriptionsItem label="Email">{{ user.username }}</ElDescriptionsItem>
        <ElDescriptionsItem label="Role">{{ user.desc }}</ElDescriptionsItem>
        <ElDescriptionsItem v-if="user.shelterName" label="Shelter">
          {{ user.shelterName }}
        </ElDescriptionsItem>
      </ElDescriptions>
    </ElCard>
  </Page>
</template>
