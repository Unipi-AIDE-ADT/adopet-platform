<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'DashboardView' });
</script>

<template>
  <Page :title="$t('page.dashboard.title')" />
</template>
