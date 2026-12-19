<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'AnalyticsView' });
</script>

<template>
  <Page :title="$t('page.analytics.title')" />
</template>
