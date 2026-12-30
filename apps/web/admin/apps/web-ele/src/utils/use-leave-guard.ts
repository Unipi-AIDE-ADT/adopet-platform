import type { RouteLocationNormalized } from 'vue-router';

import { onBeforeRouteLeave, onBeforeRouteUpdate } from 'vue-router';

import { LOGIN_PATH } from '@vben/constants';

import { ElMessageBox } from 'element-plus';

/** Asks before leaving a page with unsaved changes. */
export function useLeaveGuard(hasChanges: () => boolean) {
  async function mayLeave(to: RouteLocationNormalized) {
    if (!hasChanges() || to.path === LOGIN_PATH) return true;
    return ElMessageBox.confirm(
      'Your changes are not saved yet.',
      'Leave this page?',
      { cancelButtonText: 'Stay', confirmButtonText: 'Leave', type: 'warning' },
    ).then(
      () => true,
      () => false,
    );
  }
  onBeforeRouteLeave(mayLeave);
  onBeforeRouteUpdate(mayLeave);
}
