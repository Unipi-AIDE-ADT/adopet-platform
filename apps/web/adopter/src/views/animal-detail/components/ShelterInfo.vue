<script setup>
import { computed, onMounted, ref } from 'vue'
import Api from '@/api'
import BaseButton from '@/shared/components/BaseButton.vue'
import LoadingSpinner from '@/shared/components/LoadingSpinner.vue'
import { SPECIES } from '@/shared/utils/constants'

const props = defineProps({
  shelterId: { type: String, required: true },
})

const shelter = ref(null)
const error = ref('')

const address = computed(() => {
  const { street, zipCode, city, province, country } = shelter.value.address ?? {}
  return [street, [zipCode, city].filter(Boolean).join(' '), province, country].filter(Boolean).join(', ')
})
const accepts = computed(() => (shelter.value.speciesAccepted ?? []).map((species) => SPECIES[species]).join(', '))

/** Only normal web addresses become a link. */
const website = computed(() => {
  const link = shelter.value.contact?.website ?? ''
  return /^https?:\/\//i.test(link) ? link : null
})
const mapLink = computed(() => {
  const { lat, lng } = shelter.value
  if (lat == null || lng == null) return null
  return `https://www.openstreetmap.org/?mlat=${lat}&mlon=${lng}#map=15/${lat}/${lng}`
})

async function load() {
  error.value = ''
  try {
    shelter.value = await Api.shelters.get(props.shelterId)
  } catch (e) {
    error.value = e.message
  }
}
onMounted(load)
</script>

<template>
  <div v-if="error">
    <p class="form-error" role="alert">{{ error }}</p>
    <BaseButton variant="line" @click="load">Try again</BaseButton>
  </div>
  <LoadingSpinner v-else-if="!shelter" />
  <div v-else>
    <h3>{{ shelter.name }}</h3>
    <dl class="kv">
      <template v-if="address"><dt>Address</dt><dd>{{ address }}</dd></template>
      <template v-if="mapLink">
        <dt>Map</dt><dd><a :href="mapLink" target="_blank" rel="noopener">Open in OpenStreetMap</a></dd>
      </template>
      <template v-if="shelter.contact?.email">
        <dt>Email</dt><dd><a :href="`mailto:${shelter.contact.email}`">{{ shelter.contact.email }}</a></dd>
      </template>
      <template v-if="shelter.contact?.phone">
        <dt>Phone</dt><dd><a :href="`tel:${shelter.contact.phone.replace(/\s/g, '')}`">{{ shelter.contact.phone }}</a></dd>
      </template>
      <template v-if="website">
        <dt>Website</dt><dd><a :href="website" target="_blank" rel="noopener">{{ website }}</a></dd>
      </template>
      <template v-if="accepts"><dt>Animals</dt><dd>{{ accepts }}</dd></template>
    </dl>
  </div>
</template>

<style scoped>
h3 { font-size: 1.2rem; margin: 0 0 .8rem; }
</style>
