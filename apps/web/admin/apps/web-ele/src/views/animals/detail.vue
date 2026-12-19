<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'AnimalDetailView' });
</script>

<template>
  <Page :title="$t('page.animals.detail')" />
</template>
