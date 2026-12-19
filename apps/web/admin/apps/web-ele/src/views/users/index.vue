<script lang="ts" setup>
import { Page } from '@vben/common-ui';

import { $t } from '#/locales';

defineOptions({ name: 'UsersView' });
</script>

<template>
  <Page :title="$t('page.users.title')" />
</template>
