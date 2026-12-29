import type { Router } from 'vue-router';

import type { UserInfo } from '@vben/types';

import { generateAccessible } from '@vben/access';
import { LOGIN_PATH } from '@vben/constants';
import { preferences } from '@vben/preferences';
import { useAccessStore, useUserStore } from '@vben/stores';
import { startProgress, stopProgress } from '@vben/utils';

import { accessRoutes } from '#/router/routes';
import { safeRedirect, useAuthStore } from '#/store';

const HOME = preferences.app.defaultHomePath;

/** The progress bar at the top of the page. */
function setupCommonGuard(router: Router) {
  const loadedPaths = new Set<string>();

  router.beforeEach((to) => {
    to.meta.loaded = loadedPaths.has(to.path);

    if (!to.meta.loaded && preferences.transition.progress) {
      void startProgress();
    }
    return true;
  });

  router.afterEach((to) => {
    loadedPaths.add(to.path);

    if (preferences.transition.progress) {
      void stopProgress();
    }
  });
}

/** Who may open which page. The API checks every request again. */
function setupAccessGuard(router: Router) {
  router.beforeEach(async (to) => {
    const accessStore = useAccessStore();
    const userStore = useUserStore();
    const authStore = useAuthStore();
    const user = (userStore.userInfo ??
      (await authStore.restore())) as null | UserInfo;

    if (to.path === LOGIN_PATH) {
      return user ? (safeRedirect(to.query.redirect) ?? user.homePath) : true;
    }
    if (!user) {
      const query = to.path === HOME ? {} : { redirect: to.fullPath };
      return { path: LOGIN_PATH, query, replace: true };
    }

    // The first page after signing in: create the menu and the pages of this role.
    if (!accessStore.isAccessChecked) {
      const { accessibleMenus, accessibleRoutes } = await generateAccessible(
        preferences.app.accessMode,
        { roles: user.roles, router, routes: accessRoutes },
      );
      accessStore.setAccessMenus(accessibleMenus);
      accessStore.setAccessRoutes(accessibleRoutes);
      accessStore.setIsAccessChecked(true);
      // The router did not know these pages yet, so it looks the address up again.
      return { ...router.resolve(to.fullPath), replace: true };
    }

    // "/" leads to the dashboard; a super admin starts on another page.
    if (to.path === HOME && user.homePath !== HOME) {
      return { path: user.homePath, replace: true };
    }

    // Vben keeps the pages of the previous user until the browser reloads. Without this check,
    // staff could open a super admin's page after signing in on the same tab.
    const allowed = to.meta.authority;
    if (allowed && !allowed.some((role) => user.roles?.includes(role))) {
      const path = to.path.split('/').slice(1);
      return { name: 'FallbackNotFound', params: { path }, replace: true };
    }
    return true;
  });
}

function createRouterGuard(router: Router) {
  setupCommonGuard(router);
  setupAccessGuard(router);
}

export { createRouterGuard };
