<script lang="ts" setup>
import type { ApplicationApi } from '#/api';

import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { Page } from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { IconifyIcon } from '@vben/icons';
import { useUserStore } from '@vben/stores';

import {
  ElButton,
  ElCard,
  ElDescriptions,
  ElDescriptionsItem,
  ElEmpty,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElSkeleton,
  ElTag,
} from 'element-plus';

import {
  approveApplicationApi,
  openApplicationApi,
  rejectApplicationApi,
  releaseApplicationApi,
} from '#/api';
import AnimalCell from '#/components/animal-cell.vue';
import {
  ANIMAL_STATUS,
  APPLICATION_STATUS,
  EXPERIENCE,
  HOUSING,
} from '#/constants/labels';
import { $t } from '#/locales';
import { formatDate } from '#/utils/format';

defineOptions({ name: 'ApplicationDetailView' });

const id = String(useRoute().params.id);
const router = useRouter();
const userStore = useUserStore();
const { closeCurrentTab, setTabTitle } = useTabs();

const review = ref<ApplicationApi.Review | null>(null);
const problem = ref('');
const note = ref('');
const deciding = ref<'' | 'approve' | 'reject'>('');

const application = computed(() => review.value?.application);
const isPending = computed(() => application.value?.status === 'PENDING');
const animalName = computed(
  () => application.value?.animal.name || 'this animal',
);

/** The API writes its codes in these sentences: "BEGINNER (needs EXPERT)". */
function toReadable(text: string) {
  return text.replaceAll(
    /[A-Z]{5,}/g,
    (code) => EXPERIENCE[code] ?? HOUSING[code] ?? code,
  );
}

async function load() {
  problem.value = '';
  try {
    review.value = await openApplicationApi(id);
    setTabTitle(`Review: ${review.value.adopterName}`);
  } catch (error: any) {
    problem.value = error.message;
  }
}
onMounted(load);

// Without this, colleagues would wait until the 5 minutes are over.
onBeforeUnmount(() => {
  if (isPending.value && userStore.userInfo) {
    releaseApplicationApi(id).catch(() => {});
  }
});

async function backToQueue() {
  await closeCurrentTab();
  await router.push('/applications');
}

async function decide(decision: 'approve' | 'reject') {
  const text = note.value.trim();
  if (decision === 'reject' && !text) {
    ElMessage.warning('Write a note first: the adopter reads why.');
    return;
  }
  const { adopterName } = review.value!;
  const sure = await ElMessageBox.confirm(
    decision === 'approve'
      ? `${animalName.value} is marked as adopted, and all other applications for ${animalName.value} are rejected.`
      : `${adopterName} is told, and can read your note.`,
    decision === 'approve'
      ? `Approve ${adopterName}?`
      : `Reject ${adopterName}?`,
    {
      confirmButtonText: decision === 'approve' ? 'Approve' : 'Reject',
      type: 'warning',
    },
  ).catch(() => false);
  if (!sure) return;

  deciding.value = decision;
  try {
    await (decision === 'approve'
      ? approveApplicationApi(id, text || undefined)
      : rejectApplicationApi(id, text));
    review.value!.application.status =
      decision === 'approve' ? 'APPROVED' : 'REJECTED';
    ElMessage.success(
      decision === 'approve'
        ? `${adopterName} may adopt ${animalName.value}.`
        : `The application of ${adopterName} was rejected.`,
    );
    await backToQueue();
  } catch (error: any) {
    // Decided or withdrawn in the meantime: show how it is now.
    if (error.response?.status === 409) await load();
  } finally {
    deciding.value = '';
  }
}
</script>

<template>
  <Page>
    <template #title>
      <div class="flex items-center gap-3">
        <h1 class="text-lg font-semibold">
          {{ review?.adopterName ?? $t('page.applications.detail') }}
        </h1>
        <ElTag
          v-if="application"
          :type="APPLICATION_STATUS[application.status]?.type"
        >
          {{ APPLICATION_STATUS[application.status]?.label }}
        </ElTag>
      </div>
    </template>
    <template v-if="application" #description>
      <p class="text-muted-foreground">
        Sent on {{ formatDate(application.createdAt) }}
      </p>
    </template>

    <ElCard v-if="problem" shadow="never">
      <ElEmpty :description="problem">
        <ElButton @click="backToQueue">Back to the applications</ElButton>
        <ElButton type="primary" @click="load">Try again</ElButton>
      </ElEmpty>
    </ElCard>
    <ElCard v-else-if="!review || !application" shadow="never">
      <ElSkeleton :rows="8" />
    </ElCard>
    <div v-else class="grid gap-4 xl:grid-cols-2">
      <ElCard header="Animal" shadow="never">
        <div class="flex items-center justify-between gap-3">
          <AnimalCell
            :name="application.animal.name"
            :photo-url="application.animal.photoUrl"
            :text="application.animal.breed"
          />
          <div v-if="review.animal" class="flex items-center gap-3">
            <ElTag :type="ANIMAL_STATUS[review.animal.status]?.type">
              {{ ANIMAL_STATUS[review.animal.status]?.label }}
            </ElTag>
            <RouterLink
              class="text-primary"
              :to="`/animals/${review.animal.id}`"
            >
              Open
            </RouterLink>
          </div>
          <span v-else class="text-muted-foreground">No longer listed</span>
        </div>
      </ElCard>

      <ElCard header="Message" shadow="never">
        <p class="whitespace-pre-line break-words">
          {{ application.message || 'No message.' }}
        </p>
      </ElCard>

      <ElCard header="Does the home fit?" shadow="never">
        <p v-if="review.fitChecks.length === 0" class="text-muted-foreground">
          This cannot be checked: the home profile or the animal is missing.
        </p>
        <ul v-else class="space-y-3">
          <li
            v-for="check in review.fitChecks"
            :key="check.label"
            class="flex items-start gap-3"
          >
            <IconifyIcon
              class="mt-0.5 size-5 shrink-0"
              :class="check.ok ? 'text-green-600' : 'text-red-600'"
              :icon="check.ok ? 'lucide:circle-check' : 'lucide:circle-x'"
            />
            <div>
              <b>{{ check.label }}</b>
              <span v-if="!check.ok"> does not fit</span>
              <div class="text-muted-foreground">
                {{ toReadable(check.detail) }}
              </div>
            </div>
          </li>
        </ul>
      </ElCard>

      <ElCard header="Home, as sent with the application" shadow="never">
        <p v-if="!review.household" class="text-muted-foreground">
          No home profile was sent.
        </p>
        <ElDescriptions v-else :column="1" label-width="130">
          <ElDescriptionsItem label="City">
            {{ review.household.city || 'Not set' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Home">
            {{ HOUSING[review.household.housing.type] }},
            {{ review.household.housing.areaSqm }} m²,
            {{ review.household.housing.isRented ? 'rented' : 'owned' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Garden">
            {{ review.household.housing.hasGarden ? 'Yes' : 'No' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Children">
            {{ review.household.household.hasChildren ? 'Yes' : 'No' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Other pets">
            {{ review.household.household.otherPets?.join(', ') || 'None' }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Experience">
            {{ EXPERIENCE[review.household.experience] }}
          </ElDescriptionsItem>
          <ElDescriptionsItem label="Away from home">
            {{ review.household.hoursAwayDaily }} hours a day
          </ElDescriptionsItem>
        </ElDescriptions>
      </ElCard>

      <ElCard class="xl:col-span-2" header="Decision" shadow="never">
        <template v-if="isPending">
          <label class="mb-2 block" for="decision-note">
            Note for {{ review.adopterName }} (required when you reject)
          </label>
          <ElInput
            id="decision-note"
            v-model="note"
            maxlength="1000"
            :rows="3"
            show-word-limit
            type="textarea"
          />
          <div class="mt-4">
            <ElButton
              :disabled="!!deciding"
              :loading="deciding === 'approve'"
              type="primary"
              @click="decide('approve')"
            >
              Approve
            </ElButton>
            <ElButton
              :disabled="!!deciding"
              :loading="deciding === 'reject'"
              plain
              type="danger"
              @click="decide('reject')"
            >
              Reject
            </ElButton>
          </div>
        </template>
        <template v-else>
          <p>
            {{ APPLICATION_STATUS[application.status]?.label }}
            <template v-if="application.decidedAt">
              on {{ formatDate(application.decidedAt) }}
            </template>
          </p>
          <p class="mt-2 whitespace-pre-line break-words text-muted-foreground">
            {{ application.staffNote || 'No note.' }}
          </p>
        </template>
      </ElCard>
    </div>
  </Page>
</template>
