<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import welcomePhoto from '@/assets/images/welcome.jpg'
import { safeRedirect } from '@/router/guards'
import RegisterForm from './components/RegisterForm.vue'
import SignInForm from './components/SignInForm.vue'

defineOptions({ name: 'AuthView' })

const route = useRoute()
const router = useRouter()

const registering = computed(() => route.name === 'register')

function goOn() {
  router.replace(safeRedirect(route.query.redirect))
}
</script>

<template>
  <div class="split">
    <div class="photo">
      <img :src="welcomePhoto" alt="A dog and two cats on a red armchair" width="1600" height="900">
    </div>

    <div v-if="registering" class="auth-copy">
      <p class="smallcaps">Adopet</p>
      <h1>Create an account</h1>
      <p>Register to save animals, apply for adoption, and see how well each animal fits your home.</p>
      <RegisterForm @done="goOn" />
      <p class="auth-switch">
        Already have an account?
        <RouterLink :to="{ name: 'sign-in', query: route.query }">Sign in</RouterLink>
      </p>
    </div>

    <div v-else class="auth-copy">
      <p class="smallcaps">Adopet</p>
      <h1>Sign in</h1>
      <p>Save animals, send an application, and see a match against your home, your hours away, and who lives with you.</p>
      <SignInForm @done="goOn" />
      <p class="auth-switch">
        Don't have an account?
        <RouterLink :to="{ name: 'register', query: route.query }">Register here</RouterLink>
      </p>
    </div>
  </div>
</template>

<style scoped>
.split { display: grid; grid-template-columns: 1.05fr .95fr; min-height: calc(100vh - 3px); }
.photo { position: relative; min-height: 16rem; overflow: hidden; background: var(--photo); }
.photo img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; object-position: center 28%; }
.auth-copy { padding: 3rem 2rem; width: 100%; max-width: 34rem; margin: auto; }
.auth-copy h1 { font-size: clamp(2.2rem, 4.5vw, 3.4rem); line-height: .98; margin: .3rem 0 .7rem; }
.auth-copy form { margin-top: 1.4rem; }
.auth-switch { margin: 1.2rem 0 0; padding-top: 1.1rem; border-top: 1px solid var(--line); color: var(--muted); }
.auth-switch a { font-weight: 600; }

@media (max-width: 959px) {
  .split { grid-template-columns: 1fr; }
  .photo { min-height: 14rem; max-height: 38vh; }
}
@media (max-width: 720px) {
  .auth-copy { padding: 2rem 1.1rem 3rem; }
}
</style>
