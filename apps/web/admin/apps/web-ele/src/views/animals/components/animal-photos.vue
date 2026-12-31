<script lang="ts" setup>
import type { UploadRequestOptions } from 'element-plus';

import type { AnimalApi } from '#/api';

import { ref } from 'vue';

import {
  ElButton,
  ElCard,
  ElImage,
  ElMessage,
  ElMessageBox,
  ElTag,
  ElUpload,
} from 'element-plus';

import { addPhotoApi, deletePhotoApi, getAnimalApi } from '#/api';

const props = defineProps<{ animal: AnimalApi.Detail }>();
const emit = defineEmits<{ changed: [animal: AnimalApi.Detail] }>();

const TYPES = ['image/jpeg', 'image/png', 'image/webp'];
const MAX_BYTES = 5 * 1024 * 1024;
const busy = ref(false);

/** The API checks the same; asking here saves the user a useless upload. */
function check(file: File) {
  if (!TYPES.includes(file.type)) {
    ElMessage.error('Choose a JPEG, PNG or WebP picture.');
    return false;
  }
  if (file.size > MAX_BYTES) {
    ElMessage.error('The picture may be 5 MB at most.');
    return false;
  }
  return true;
}

async function upload({ file }: UploadRequestOptions) {
  busy.value = true;
  try {
    emit('changed', await addPhotoApi(props.animal.id, file));
    ElMessage.success('The photo was added.');
  } catch {
    // the request client has already shown why
  } finally {
    busy.value = false;
  }
}

async function remove(photo: AnimalApi.Photo) {
  const sure = await ElMessageBox.confirm(
    'The photo cannot be brought back.',
    'Delete this photo?',
    { confirmButtonText: 'Delete', type: 'warning' },
  ).catch(() => false);
  if (!sure) return;
  busy.value = true;
  try {
    await deletePhotoApi(props.animal.id, photo.key);
    emit('changed', await getAnimalApi(props.animal.id));
    ElMessage.success('The photo was deleted.');
  } catch {
    // the request client has already shown why
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <ElCard shadow="never">
    <template #header>
      <div class="flex items-center justify-between">
        <span>Photos</span>
        <ElUpload
          :accept="TYPES.join(',')"
          :before-upload="check"
          :disabled="busy"
          :http-request="upload"
          :show-file-list="false"
        >
          <ElButton :loading="busy" tag="span">Add photo</ElButton>
        </ElUpload>
      </div>
    </template>
    <p v-if="animal.photos.length === 0" class="text-muted-foreground">
      No photos yet. The first photo is the one adopters see in the list.
    </p>
    <ul v-else class="flex flex-wrap gap-4">
      <li v-for="(photo, index) in animal.photos" :key="photo.key">
        <ElImage
          :alt="`Photo ${index + 1} of ${animal.name || 'this animal'}`"
          class="block size-40 rounded"
          fit="cover"
          :src="photo.url"
        />
        <div class="mt-1 flex h-6 items-center justify-between">
          <ElTag v-if="index === 0" size="small">Cover</ElTag>
          <span v-else></span>
          <ElButton
            :aria-label="`Delete photo ${index + 1}`"
            :disabled="busy"
            link
            type="danger"
            @click="remove(photo)"
          >
            Delete
          </ElButton>
        </div>
      </li>
    </ul>
  </ElCard>
</template>
