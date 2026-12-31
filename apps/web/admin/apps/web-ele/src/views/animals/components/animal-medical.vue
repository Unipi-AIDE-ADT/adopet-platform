<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus';

import type { AnimalApi } from '#/api';

import { computed, ref } from 'vue';

import {
  ElButton,
  ElCard,
  ElDatePicker,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElOption,
  ElSelect,
  ElTable,
  ElTableColumn,
} from 'element-plus';

import { addMedicalRecordApi } from '#/api';
import { MEDICAL_TYPES } from '#/constants/labels';
import { formatDate } from '#/utils/format';

const props = defineProps<{ animal: AnimalApi.Detail }>();
const emit = defineEmits<{ changed: [animal: AnimalApi.Detail] }>();

const newestFirst = computed(() =>
  props.animal.medicalRecords.toSorted((a, b) => b.date.localeCompare(a.date)),
);

const open = ref(false);
const saving = ref(false);
const formRef = ref<FormInstance>();
const values = ref({ date: '', note: '', type: '' });
const rules: FormRules = {
  date: { message: 'Choose a date', required: true },
  type: { message: 'Choose what was done', required: true, trigger: 'change' },
};
const isFuture = (day: Date) => day.getTime() > Date.now();

function start() {
  values.value = { date: '', note: '', type: '' };
  open.value = true;
}

async function save() {
  if (!(await formRef.value?.validate().catch(() => false))) return;
  saving.value = true;
  try {
    const { date, note, type } = values.value;
    emit(
      'changed',
      await addMedicalRecordApi(props.animal.id, {
        date,
        note: note.trim() || null,
        type,
      }),
    );
    open.value = false;
    ElMessage.success('The medical record was added.');
  } catch {
    // the request client has already shown why
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <ElCard shadow="never">
    <template #header>
      <div class="flex items-center justify-between">
        <span>Medical records</span>
        <ElButton @click="start">Add record</ElButton>
      </div>
    </template>
    <ElTable :data="newestFirst">
      <template #empty>No medical records yet.</template>
      <ElTableColumn label="Date" width="130">
        <template #default="{ row }">{{ formatDate(row.date) }}</template>
      </ElTableColumn>
      <ElTableColumn label="Type" prop="type" width="160" />
      <ElTableColumn label="Note" min-width="200" prop="note" />
    </ElTable>

    <ElDialog
      v-model="open"
      append-to-body
      destroy-on-close
      title="Add a medical record"
      width="min(480px, 92vw)"
    >
      <ElForm
        id="medical-form"
        ref="formRef"
        label-position="top"
        :model="values"
        :rules="rules"
        @submit.prevent="save"
      >
        <ElFormItem label="Type" prop="type">
          <ElSelect v-model="values.type" allow-create filterable>
            <ElOption
              v-for="type in MEDICAL_TYPES"
              :key="type"
              :label="type"
              :value="type"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Date" prop="date">
          <ElDatePicker
            v-model="values.date"
            :disabled-date="isFuture"
            format="D MMM YYYY"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </ElFormItem>
        <ElFormItem label="Note" prop="note">
          <ElInput
            v-model="values.note"
            maxlength="1000"
            :rows="3"
            type="textarea"
          />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="open = false">Cancel</ElButton>
        <ElButton
          form="medical-form"
          :loading="saving"
          native-type="submit"
          type="primary"
        >
          Add record
        </ElButton>
      </template>
    </ElDialog>
  </ElCard>
</template>
