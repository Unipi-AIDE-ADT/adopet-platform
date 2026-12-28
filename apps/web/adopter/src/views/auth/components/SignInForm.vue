<script setup>
import { reactive, ref } from 'vue'
import { useStore } from 'vuex'
import BaseButton from '@/shared/components/BaseButton.vue'

const emit = defineEmits(['done'])
const store = useStore()

const form = reactive({ email: '', password: '' })
const sending = ref(false)
const error = ref('')

async function submit() {
  sending.value = true
  error.value = ''
  try {
    await store.dispatch('auth/signIn', form)
    emit('done')
  } catch (e) {
    error.value = e.message
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <form @submit.prevent="submit">
    <label class="field">Email
      <input v-model.trim="form.email" type="email" name="email" autocomplete="username" required>
    </label>
    <label class="field">Password
      <input v-model="form.password" type="password" name="password" autocomplete="current-password" required>
    </label>
    <p class="form-error" role="alert">{{ error }}</p>
    <div class="row-actions">
      <BaseButton type="submit" :loading="sending">Sign in</BaseButton>
      <BaseButton variant="line" to="/">Browse the animals</BaseButton>
    </div>
  </form>
</template>
