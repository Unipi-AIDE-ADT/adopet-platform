<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { safeRedirect } from '@/router/guards'
import SplitPage from '@/shared/layout/SplitPage.vue'
import RegisterForm from './components/RegisterForm.vue'
import SignInForm from './components/SignInForm.vue'

defineOptions({ name: 'AuthView' })

const route = useRoute()
const router = useRouter()

const registering = computed(() => route.name === 'register')

function signedIn() {
  router.replace(safeRedirect(route.query.redirect))
}

/** A new account has no home profile yet. The wizard passes the redirect on when it is done. */
function registered() {
  router.replace({ name: 'profile-setup', query: route.query })
}
</script>

<template>
  <SplitPage>
    <template v-if="registering">
      <p class="smallcaps">Adopet</p>
      <h1>Create an account</h1>
      <p>Register as an adopter. Next, you describe your home in six short steps, so every animal can show a match.</p>
      <RegisterForm class="form" @done="registered" />
      <p class="switch-form">
        Already have an account?
        <RouterLink :to="{ name: 'sign-in', query: route.query }">Sign in</RouterLink>
      </p>
    </template>

    <template v-else>
      <p class="smallcaps">Adopet</p>
      <h1>Sign in</h1>
      <p>Save animals, send an application, and see a match against your home, your hours away, and who lives with you.</p>
      <SignInForm class="form" @done="signedIn" />
      <p class="switch-form">
        Don't have an account?
        <RouterLink :to="{ name: 'register', query: route.query }">Register here</RouterLink>
      </p>
    </template>
  </SplitPage>
</template>

<style scoped>
.form { margin-top: 1.4rem; }
.switch-form { margin: 1.2rem 0 0; padding-top: 1.1rem; border-top: 1px solid var(--line); color: var(--muted); }
.switch-form a { font-weight: 600; }
</style>
