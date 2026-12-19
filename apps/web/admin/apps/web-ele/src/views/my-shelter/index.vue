<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'MyShelterView' });
</script>

<template>
  <Page :title="$t('page.myShelter.title')" />
</template>
