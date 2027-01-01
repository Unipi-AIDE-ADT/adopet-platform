<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus';

import type { ShelterApi } from '#/api';

import { ref } from 'vue';

import {
  ElButton,
  ElCheckbox,
  ElCheckboxGroup,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
} from 'element-plus';

import { createShelterApi, updateShelterApi } from '#/api';
import { SPECIES } from '#/constants/labels';

const emit = defineEmits<{ saved: [] }>();

function toValues(shelter?: ShelterApi.Shelter) {
  return {
    address: {
      city: shelter?.address?.city ?? '',
      country: shelter?.address?.country ?? '',
      province: shelter?.address?.province ?? '',
      street: shelter?.address?.street ?? '',
      zipCode: shelter?.address?.zipCode ?? '',
    },
    capacity: shelter?.capacity ?? null,
    contact: {
      email: shelter?.contact?.email ?? '',
      phone: shelter?.contact?.phone ?? '',
      website: shelter?.contact?.website ?? '',
    },
    latitude: shelter?.lat ?? null,
    longitude: shelter?.lng ?? null,
    name: shelter?.name ?? '',
    speciesAccepted: [...(shelter?.speciesAccepted ?? [])],
  };
}

const open = ref(false);
const saving = ref(false);
const id = ref<string>();
const formRef = ref<FormInstance>();
const values = ref(toValues());

const required = (message: string) => ({ message, required: true });
const requiredText = (message: string) => ({
  ...required(message),
  whitespace: true,
});
const rules: FormRules = {
  'address.city': requiredText('Enter a city'),
  'address.country': requiredText('Enter a country'),
  capacity: required('Enter how many animals fit'),
  'contact.email': { message: 'Enter a valid email address', type: 'email' },
  latitude: required('Enter the latitude'),
  longitude: required('Enter the longitude'),
  name: requiredText('Enter a name'),
  speciesAccepted: {
    message: 'Choose at least one species',
    required: true,
    type: 'array',
  },
};

/** Without a shelter, the dialog adds a new one. */
function show(shelter?: ShelterApi.Shelter) {
  id.value = shelter?.id;
  values.value = toValues(shelter);
  open.value = true;
}
defineExpose({ show });

/** Empty text is stored as "not set". */
function clean<T extends Record<string, string>>(texts: T) {
  return Object.fromEntries(
    Object.entries(texts).map(([key, text]) => [key, text.trim() || null]),
  ) as { [K in keyof T]: null | string };
}

async function save() {
  if (!(await formRef.value?.validate().catch(() => false))) return;
  saving.value = true;
  try {
    const input = {
      ...values.value,
      address: clean(values.value.address),
      contact: clean(values.value.contact),
      name: values.value.name.trim(),
    } as ShelterApi.Input;
    await (id.value
      ? updateShelterApi(id.value, input)
      : createShelterApi(input));
    open.value = false;
    ElMessage.success(`${input.name} was saved.`);
    emit('saved');
  } catch {
    // the request client has already shown why
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <ElDialog
    v-model="open"
    append-to-body
    :close-on-click-modal="false"
    destroy-on-close
    :title="id ? 'Edit shelter' : 'Add shelter'"
    width="min(680px, 92vw)"
  >
    <ElForm
      id="shelter-form"
      ref="formRef"
      label-position="top"
      :model="values"
      novalidate
      :rules="rules"
      @submit.prevent="save"
    >
      <div class="grid gap-x-4 sm:grid-cols-2">
        <ElFormItem label="Name" prop="name">
          <ElInput v-model="values.name" maxlength="200" />
        </ElFormItem>
        <ElFormItem label="Capacity (animals)" prop="capacity">
          <ElInputNumber
            v-model="values.capacity"
            :min="0"
            :precision="0"
            :value-on-clear="null"
          />
        </ElFormItem>
        <ElFormItem label="Street" prop="address.street">
          <ElInput v-model="values.address.street" maxlength="200" />
        </ElFormItem>
        <ElFormItem label="ZIP code" prop="address.zipCode">
          <ElInput v-model="values.address.zipCode" maxlength="20" />
        </ElFormItem>
        <ElFormItem label="City" prop="address.city">
          <ElInput v-model="values.address.city" maxlength="100" />
        </ElFormItem>
        <ElFormItem label="Province or state" prop="address.province">
          <ElInput v-model="values.address.province" maxlength="100" />
        </ElFormItem>
        <ElFormItem label="Country" prop="address.country">
          <ElInput v-model="values.address.country" maxlength="100" />
        </ElFormItem>
        <div class="grid grid-cols-2 gap-x-4">
          <ElFormItem label="Latitude" prop="latitude">
            <ElInputNumber
              v-model="values.latitude"
              :controls="false"
              :max="90"
              :min="-90"
              style="width: 100%"
              :value-on-clear="null"
            />
          </ElFormItem>
          <ElFormItem label="Longitude" prop="longitude">
            <ElInputNumber
              v-model="values.longitude"
              :controls="false"
              :max="180"
              :min="-180"
              style="width: 100%"
              :value-on-clear="null"
            />
          </ElFormItem>
        </div>
        <ElFormItem label="Email" prop="contact.email">
          <ElInput v-model="values.contact.email" />
        </ElFormItem>
        <ElFormItem label="Phone" prop="contact.phone">
          <ElInput v-model="values.contact.phone" maxlength="30" />
        </ElFormItem>
        <ElFormItem label="Website" prop="contact.website">
          <ElInput v-model="values.contact.website" maxlength="200" />
        </ElFormItem>
      </div>
      <ElFormItem label="Species it accepts" prop="speciesAccepted">
        <ElCheckboxGroup v-model="values.speciesAccepted">
          <ElCheckbox
            v-for="(label, code) in SPECIES"
            :key="code"
            :label="label"
            :value="code"
          />
        </ElCheckboxGroup>
      </ElFormItem>
    </ElForm>
    <template #footer>
      <ElButton @click="open = false">Cancel</ElButton>
      <ElButton
        form="shelter-form"
        :loading="saving"
        native-type="submit"
        type="primary"
      >
        Save shelter
      </ElButton>
    </template>
  </ElDialog>
</template>
