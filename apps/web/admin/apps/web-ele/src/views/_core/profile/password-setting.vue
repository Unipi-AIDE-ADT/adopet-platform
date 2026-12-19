<script setup lang="ts">
import type { VbenFormSchema } from '#/adapter/form';

import { computed } from 'vue';

import { ProfilePasswordSetting, z } from '@vben/common-ui';

import { ElMessage } from 'element-plus';

const formSchema = computed((): VbenFormSchema[] => {
  return [
    {
      fieldName: 'oldPassword',
      label: 'Current password',
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: 'Enter your current password',
      },
    },
    {
      fieldName: 'newPassword',
      label: 'New password',
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: 'Enter a new password',
      },
    },
    {
      fieldName: 'confirmPassword',
      label: 'Confirm password',
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: 'Enter the new password again',
      },
      dependencies: {
        rules(values) {
          const { newPassword } = values;
          return z
            .string({ error: 'Enter the new password again' })
            .min(1, { message: 'Enter the new password again' })
            .refine((value) => value === newPassword, {
              message: 'The passwords do not match',
            });
        },
        triggerFields: ['newPassword'],
      },
    },
  ];
});

function handleSubmit() {
  ElMessage.success('Password changed');
}
</script>
<template>
  <ProfilePasswordSetting
    class="w-1/3"
    :form-schema="formSchema"
    @submit="handleSubmit"
  />
</template>
