<script lang="ts" setup>
import { computed } from 'vue';
import { useRouter } from 'vue-router';

import { BasicLayout, UserDropdown } from '@vben/layouts';
import { useUserStore } from '@vben/stores';

import { $t } from '#/locales';
import { useAuthStore } from '#/store';

const router = useRouter();
const userStore = useUserStore();
const authStore = useAuthStore();

const user = computed(() => userStore.userInfo);
const menus = [
  {
    handler: () => router.push({ name: 'Profile' }),
    icon: 'lucide:user',
    text: $t('page.auth.profile'),
  },
];
</script>

<template>
  <BasicLayout
    :avatar="user?.avatar"
    :text="user?.realName"
    @logout="authStore.logout"
  >
    <template #user-dropdown>
      <UserDropdown
        :avatar="user?.avatar"
        :avatar-dot="false"
        :description="user?.username"
        :menus="menus"
        :tag-text="user?.desc"
        :text="user?.realName"
        @logout="authStore.logout"
      />
    </template>
  </BasicLayout>
</template>
