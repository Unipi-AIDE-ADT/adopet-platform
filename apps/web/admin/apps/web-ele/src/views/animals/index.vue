<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'AnimalsView' });
</script>

<template>
  <Page :title="$t('page.animals.title')" />
</template>
