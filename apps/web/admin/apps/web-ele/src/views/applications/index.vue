<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'ApplicationsView' });
</script>

<template>
  <Page :title="$t('page.applications.title')" />
</template>
