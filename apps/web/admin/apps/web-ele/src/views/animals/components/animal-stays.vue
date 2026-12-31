<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus';

import type { AnimalApi } from '#/api';

import { computed, ref } from 'vue';

import {
  ElButton,
  ElCard,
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

import { closeStayApi, newIntakeApi } from '#/api';
import {
  INTAKE_CONDITIONS,
  INTAKE_TYPES,
  OUTCOME_TYPES,
} from '#/constants/labels';
import { formatDate } from '#/utils/format';

const props = defineProps<{ animal: AnimalApi.Detail }>();
const emit = defineEmits<{ changed: [animal: AnimalApi.Detail] }>();

const newestFirst = computed(() => props.animal.stays.toReversed());
/** In the shelter: the stay can be closed. Gone: a new one can start. */
const inShelter = computed(() =>
  props.animal.stays.some((stay) => !stay.outcomeDate),
);

const emptyValues = () => ({
  foundLocation: '',
  intakeCondition: '',
  intakeType: '',
  outcomeSubtype: '',
  outcomeType: '',
});
const open = ref(false);
const saving = ref(false);
const formRef = ref<FormInstance>();
const values = ref(emptyValues());
const rules: FormRules = {
  intakeType: {
    message: 'Choose how the animal came in',
    required: true,
    trigger: 'change',
  },
  outcomeType: {
    message: 'Choose how the stay ended',
    required: true,
    trigger: 'change',
  },
};

function start() {
  values.value = emptyValues();
  open.value = true;
}

async function save() {
  if (!(await formRef.value?.validate().catch(() => false))) return;
  saving.value = true;
  try {
    const { id } = props.animal;
    const input = values.value;
    const animal = inShelter.value
      ? await closeStayApi(id, {
          outcomeSubtype: input.outcomeSubtype.trim() || undefined,
          outcomeType: input.outcomeType,
        })
      : await newIntakeApi(id, {
          foundLocation: input.foundLocation.trim() || undefined,
          intakeCondition: input.intakeCondition || undefined,
          intakeType: input.intakeType,
        });
    ElMessage.success(
      inShelter.value
        ? 'The stay was closed.'
        : 'The animal is available again.',
    );
    open.value = false;
    emit('changed', animal);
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
        <span>Stays in the shelter</span>
        <ElButton @click="start">
          {{ inShelter ? 'Close stay' : 'New intake' }}
        </ElButton>
      </div>
    </template>
    <ElTable :data="newestFirst">
      <template #empty>No stays recorded.</template>
      <ElTableColumn label="Came in" width="130">
        <template #default="{ row }">{{ formatDate(row.intakeDate) }}</template>
      </ElTableColumn>
      <ElTableColumn label="How" min-width="140" prop="intakeType" />
      <ElTableColumn label="Condition" min-width="110" prop="intakeCondition" />
      <ElTableColumn label="Found at" min-width="160" prop="foundLocation" />
      <ElTableColumn label="Left" width="130">
        <template #default="{ row }">
          {{ row.outcomeDate ? formatDate(row.outcomeDate) : 'Still here' }}
        </template>
      </ElTableColumn>
      <ElTableColumn label="Outcome" min-width="160">
        <template #default="{ row }">
          {{
            [row.outcomeType, row.outcomeSubtype].filter(Boolean).join(', ')
          }}
        </template>
      </ElTableColumn>
    </ElTable>

    <ElDialog
      v-model="open"
      append-to-body
      destroy-on-close
      :title="inShelter ? 'Close this stay' : 'New intake'"
      width="min(480px, 92vw)"
    >
      <p class="mb-4 text-muted-foreground">
        {{
          inShelter
            ? 'The animal leaves the shelter and is no longer up for adoption. Adoptions are recorded by approving an application.'
            : 'The animal is back in the shelter and available for adoption.'
        }}
      </p>
      <ElForm
        id="stay-form"
        ref="formRef"
        label-position="top"
        :model="values"
        :rules="rules"
        @submit.prevent="save"
      >
        <template v-if="inShelter">
          <ElFormItem label="Outcome" prop="outcomeType">
            <ElSelect v-model="values.outcomeType" allow-create filterable>
              <ElOption
                v-for="type in OUTCOME_TYPES"
                :key="type"
                :label="type"
                :value="type"
              />
            </ElSelect>
          </ElFormItem>
          <ElFormItem label="Details" prop="outcomeSubtype">
            <ElInput
              v-model="values.outcomeSubtype"
              maxlength="50"
              placeholder="For example: Partner"
            />
          </ElFormItem>
        </template>
        <template v-else>
          <ElFormItem label="How it came in" prop="intakeType">
            <ElSelect v-model="values.intakeType" allow-create filterable>
              <ElOption
                v-for="type in INTAKE_TYPES"
                :key="type"
                :label="type"
                :value="type"
              />
            </ElSelect>
          </ElFormItem>
          <ElFormItem label="Condition" prop="intakeCondition">
            <ElSelect v-model="values.intakeCondition" allow-create filterable>
              <ElOption
                v-for="condition in INTAKE_CONDITIONS"
                :key="condition"
                :label="condition"
                :value="condition"
              />
            </ElSelect>
          </ElFormItem>
          <ElFormItem label="Found at" prop="foundLocation">
            <ElInput v-model="values.foundLocation" maxlength="200" />
          </ElFormItem>
        </template>
      </ElForm>
      <template #footer>
        <ElButton @click="open = false">Cancel</ElButton>
        <ElButton
          form="stay-form"
          :loading="saving"
          native-type="submit"
          type="primary"
        >
          {{ inShelter ? 'Close stay' : 'Save intake' }}
        </ElButton>
      </template>
    </ElDialog>
  </ElCard>
</template>
