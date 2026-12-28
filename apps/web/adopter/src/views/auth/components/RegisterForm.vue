<script setup>
import { reactive, ref } from 'vue'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'

const emit = defineEmits(['done'])
const store = useStore()

const form = reactive({ name: '', email: '', password: '', confirm: '' })
const sending = ref(false)
const error = ref('')
const fields = ref({})

async function submit() {
  error.value = ''
  fields.value = {}
  if (form.password !== form.confirm) {
    fields.value = { confirm: 'The two passwords are different.' }
    return
  }
  sending.value = true
  try {
    await store.dispatch('auth/register', form)
    emit('done')
  } catch (e) {
    error.value = e.message
    fields.value = e.fields ?? {}
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <form @submit.prevent="submit">
    <label class="field">Full name
      <input v-model.trim="form.name" type="text" name="name" autocomplete="name" maxlength="100" required>
      <span v-if="fields.name" class="field-error">{{ fields.name }}</span>
    </label>
    <label class="field">Email
      <input v-model.trim="form.email" type="email" name="email" autocomplete="username" required>
      <span v-if="fields.email" class="field-error">{{ fields.email }}</span>
    </label>
    <div class="fgrid">
      <label class="field">Password
        <input v-model="form.password" type="password" name="password" autocomplete="new-password" minlength="8" maxlength="72" required>
        <span v-if="fields.password" class="field-error">{{ fields.password }}</span>
        <span v-else class="hint">At least 8 characters</span>
      </label>
      <label class="field">Confirm password
        <input v-model="form.confirm" type="password" name="confirm" autocomplete="new-password" maxlength="72" required>
        <span v-if="fields.confirm" class="field-error" role="alert">{{ fields.confirm }}</span>
      </label>
    </div>
    <p class="form-error" role="alert">{{ error }}</p>
    <div class="row-actions">
      <BaseButton type="submit" :loading="sending">Create account</BaseButton>
      <BaseButton variant="line" to="/">Browse the animals</BaseButton>
    </div>
  </form>
</template>
