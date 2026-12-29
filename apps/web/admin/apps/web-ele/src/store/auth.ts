import type { Recordable, UserInfo } from '@vben/types';

import type { AuthApi } from '#/api';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { LOGIN_PATH } from '@vben/constants';
import { resetAllStores, useUserStore } from '@vben/stores';

import { ElMessage } from 'element-plus';
import { defineStore } from 'pinia';

import { loginApi, logoutApi, refreshApi } from '#/api';
import { ROLES } from '#/constants/roles';
import { initialsAvatar } from '#/utils/avatar';

/** The API's user in the form that Vben's layout and menu use. Null for an adopter. */
function toUserInfo(me: AuthApi.Me): null | UserInfo {
  const role = ROLES[me.role];
  if (!role) return null;
  return {
    avatar: initialsAvatar(me.name),
    desc: role.label,
    homePath: role.homePath,
    realName: me.name,
    roles: [me.role],
    shelterId: me.shelterId,
    shelterName: me.shelterName,
    token: '',
    userId: me.id,
    username: me.email,
  };
}

/** Only addresses inside the console: "/animals" is fine, "//other-site.com" is not. */
export function safeRedirect(path: unknown) {
  return typeof path === 'string' && /^\/(?![/\\])/.test(path) ? path : null;
}

export const useAuthStore = defineStore('auth', () => {
  const userStore = useUserStore();
  const router = useRouter();

  const loginLoading = ref(false);

  /** Asks the API whether this browser is still signed in. Null when it is not. */
  async function restore() {
    try {
      const user = toUserInfo(await refreshApi());
      userStore.setUserInfo(user);
      return user;
    } catch (error: any) {
      if (error.response?.status !== 401) {
        ElMessage.error({ grouping: true, message: error.message });
      }
      return null;
    }
  }

  async function authLogin(params: Recordable<any>) {
    loginLoading.value = true;
    try {
      const { email, password } = params as AuthApi.LoginParams;
      const user = toUserInfo(await loginApi({ email, password }));
      if (!user) return;
      userStore.setUserInfo(user);
      const { redirect } = router.currentRoute.value.query;
      await router.push(safeRedirect(redirect) ?? user.homePath);
    } catch (error: any) {
      ElMessage.error({ grouping: true, message: error.message });
    } finally {
      loginLoading.value = false;
    }
  }

  /** Only the API can delete the cookies. If that fails, the user stays signed in. */
  async function logout() {
    try {
      await logoutApi();
    } catch (error: any) {
      ElMessage.error({ grouping: true, message: error.message });
      return;
    }
    resetAllStores();
    await router.replace(LOGIN_PATH);
  }

  /** The API no longer accepts the sign-in. The user comes back to the same page afterwards. */
  async function endSession() {
    const { fullPath, path } = router.currentRoute.value;
    resetAllStores();
    if (path !== LOGIN_PATH) {
      await router.replace({ path: LOGIN_PATH, query: { redirect: fullPath } });
    }
  }

  function $reset() {
    loginLoading.value = false;
  }

  return { $reset, authLogin, endSession, loginLoading, logout, restore };
});
