<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'SheltersView' });
</script>

<template>
  <Page :title="$t('page.shelters.title')" />
</template>
