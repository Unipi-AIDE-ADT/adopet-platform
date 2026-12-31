<script lang="ts" setup>
import type { FormInstance, FormRules } from 'element-plus';

import type { AnimalApi } from '#/api';

import { computed, ref, watch } from 'vue';

import {
  ElButton,
  ElCard,
  ElCheckbox,
  ElDatePicker,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
  ElOption,
  ElSelect,
} from 'element-plus';

import { createAnimalApi, getBreedsApi, updateAnimalApi } from '#/api';
import {
  EXPERIENCE,
  INTAKE_CONDITIONS,
  INTAKE_TYPES,
  SEXES,
  SIZES,
  SPECIES,
  TRAITS,
} from '#/constants/labels';
import { useLeaveGuard } from '#/utils/use-leave-guard';

/** Without an animal, the form adds a new one. */
const props = defineProps<{ animal?: AnimalApi.Detail }>();
const emit = defineEmits<{
  discard: [];
  saved: [animal: AnimalApi.Detail];
}>();

/** The values of the form. A new animal has no species, breed or sex yet. */
type Values = Omit<AnimalApi.Input, 'breed' | 'sex' | 'species' | 'version'> & {
  breed?: string;
  sex?: AnimalApi.Sex;
  species?: AnimalApi.Species;
};

function toValues(animal?: AnimalApi.Detail): Values {
  const needs = animal?.requirements;
  return {
    birthDate: animal?.birthDate ?? null,
    breed: animal?.breed,
    color: animal?.color ?? '',
    description: animal?.description ?? '',
    name: animal?.name ?? '',
    neutered: animal?.neutered ?? false,
    requirements: {
      maxHoursAlone: needs?.maxHoursAlone ?? null,
      minExperience: needs?.minExperience ?? null,
      needsGarden: needs?.needsGarden ?? false,
      okWithChildren: needs?.okWithChildren ?? true,
      okWithOtherPets: needs?.okWithOtherPets ?? true,
    },
    sex: animal?.sex,
    size: animal?.size ?? null,
    species: animal?.species,
    traits: [...(animal?.traits ?? [])].toSorted(),
    vaccinated: animal?.vaccinated ?? false,
  };
}

const toText = (values: Values) =>
  JSON.stringify({ ...values, traits: [...values.traits].toSorted() });

const formRef = ref<FormInstance>();
const values = ref(toValues(props.animal));
const saved = ref(toText(values.value)); // the values as the API has them
const version = ref(props.animal?.version);
const saving = ref(false);
const changed = computed(() => toText(values.value) !== saved.value);

function reset(animal?: AnimalApi.Detail) {
  values.value = toValues(animal);
  saved.value = toText(values.value);
  version.value = animal?.version;
}

// Adding a photo or a stay gives the animal a new version while the form may have unsaved changes.
// Take the version over only if the fields are still the ones this form started with. Otherwise a
// colleague has edited them, and the old version makes the API refuse to overwrite their work.
watch(
  () => props.animal,
  (animal) => {
    if (!changed.value) reset(animal);
    else if (toText(toValues(animal)) === saved.value) {
      version.value = animal?.version;
    }
  },
);

useLeaveGuard(() => changed.value);

const breeds = ref<string[]>([]);
async function loadBreeds(species?: AnimalApi.Species) {
  breeds.value = [];
  if (!species) return;
  try {
    const list = await getBreedsApi(species);
    if (values.value.species === species) {
      breeds.value = list.map((breed) => breed.name);
    }
  } catch {
    // the request client has already shown why; opening the list tries again
  }
}
watch(() => values.value.species, loadBreeds, { immediate: true });

function onBreedsOpen(open: boolean) {
  if (open && breeds.value.length === 0) loadBreeds(values.value.species);
}

const required = (message: string) => ({
  message,
  required: true,
  trigger: 'change',
});
const rules: FormRules = {
  breed: required('Choose a breed'),
  intakeType: required('Choose how the animal came in'),
  sex: required('Choose a sex'),
  species: required('Choose a species'),
};

const isFuture = (day: Date) => day.getTime() > Date.now();

async function save() {
  if (!(await formRef.value?.validate().catch(() => false))) return;
  saving.value = true;
  try {
    // Empty text is stored as "not set".
    const input = {
      ...values.value,
      color: values.value.color?.trim() || null,
      description: values.value.description?.trim() || null,
      name: values.value.name?.trim() || null,
      version: version.value,
    } as AnimalApi.Input;
    const result = props.animal
      ? await updateAnimalApi(props.animal.id, input)
      : await createAnimalApi(input);
    reset(result);
    ElMessage.success(`${result.name ?? 'The animal'} was saved.`);
    emit('saved', result);
  } catch {
    // the request client has already shown why
  } finally {
    saving.value = false;
  }
}

function discard() {
  reset(props.animal);
  formRef.value?.clearValidate();
  emit('discard');
}
</script>

<template>
  <ElForm
    ref="formRef"
    label-position="top"
    :model="values"
    :rules="rules"
    @submit.prevent="save"
  >
    <ElCard class="mb-4" header="Profile" shadow="never">
      <div class="grid gap-x-4 md:grid-cols-3">
        <ElFormItem label="Name" prop="name">
          <ElInput v-model="values.name" maxlength="100" />
        </ElFormItem>
        <ElFormItem label="Species" prop="species">
          <ElSelect v-model="values.species" @change="values.breed = undefined">
            <ElOption
              v-for="(label, code) in SPECIES"
              :key="code"
              :label="label"
              :value="code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Breed" prop="breed">
          <ElSelect
            v-model="values.breed"
            :disabled="!values.species"
            filterable
            :placeholder="values.species ? 'Select' : 'Choose a species first'"
            @visible-change="onBreedsOpen"
          >
            <ElOption
              v-for="breed in breeds"
              :key="breed"
              :label="breed"
              :value="breed"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Sex" prop="sex">
          <ElSelect v-model="values.sex">
            <ElOption
              v-for="(label, code) in SEXES"
              :key="code"
              :label="label"
              :value="code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Birth date" prop="birthDate">
          <ElDatePicker
            v-model="values.birthDate"
            :disabled-date="isFuture"
            format="D MMM YYYY"
            placeholder="Unknown"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </ElFormItem>
        <ElFormItem label="Size" prop="size">
          <ElSelect
            v-model="values.size"
            clearable
            placeholder="Not set"
            :value-on-clear="null"
          >
            <ElOption
              v-for="(label, code) in SIZES"
              :key="code"
              :label="label"
              :value="code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Color" prop="color">
          <ElInput v-model="values.color" maxlength="50" />
        </ElFormItem>
        <ElFormItem class="md:col-span-2" label="Traits" prop="traits">
          <ElSelect v-model="values.traits" multiple placeholder="None">
            <ElOption
              v-for="(label, code) in TRAITS"
              :key="code"
              :label="label"
              :value="code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem
          class="md:col-span-3"
          label="Description"
          prop="description"
        >
          <ElInput
            v-model="values.description"
            maxlength="5000"
            :rows="4"
            show-word-limit
            type="textarea"
          />
        </ElFormItem>
      </div>
      <ElCheckbox v-model="values.vaccinated">Vaccinated</ElCheckbox>
      <ElCheckbox v-model="values.neutered">Neutered</ElCheckbox>
    </ElCard>

    <ElCard class="mb-4" header="What the animal needs" shadow="never">
      <div class="grid gap-x-4 md:grid-cols-3">
        <ElFormItem label="Minimum experience">
          <ElSelect
            v-model="values.requirements.minExperience"
            clearable
            placeholder="Any"
            :value-on-clear="null"
          >
            <ElOption
              v-for="(label, code) in EXPERIENCE"
              :key="code"
              :label="label"
              :value="code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="Hours alone a day, at most">
          <ElInputNumber
            v-model="values.requirements.maxHoursAlone"
            :max="24"
            :min="0"
            placeholder="Any"
            :precision="0"
            :value-on-clear="null"
          />
        </ElFormItem>
      </div>
      <ElCheckbox v-model="values.requirements.okWithChildren">
        Can live with children
      </ElCheckbox>
      <ElCheckbox v-model="values.requirements.okWithOtherPets">
        Can live with other pets
      </ElCheckbox>
      <ElCheckbox v-model="values.requirements.needsGarden">
        Needs a garden
      </ElCheckbox>
    </ElCard>

    <ElCard v-if="!animal" class="mb-4" header="Intake" shadow="never">
      <div class="grid gap-x-4 md:grid-cols-3">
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
          <ElSelect
            v-model="values.intakeCondition"
            allow-create
            clearable
            filterable
          >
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
      </div>
    </ElCard>

    <div class="flex items-center gap-2">
      <ElButton
        :disabled="!changed"
        :loading="saving"
        native-type="submit"
        type="primary"
      >
        Save animal
      </ElButton>
      <ElButton v-if="changed && !saving" @click="discard">
        Discard changes
      </ElButton>
    </div>
  </ElForm>
</template>
