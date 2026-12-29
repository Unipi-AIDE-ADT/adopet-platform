import { useAppConfig } from '@vben/hooks';
import { RequestClient } from '@vben/request';

import { ElMessage } from 'element-plus';

import { useAuthStore } from '#/store';

import { refreshApi } from './core/auth';

const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

const MESSAGES: Record<number, string> = {
  401: 'Please sign in to continue.',
  403: 'You are not allowed to do this.',
  404: 'This was not found.',
  413: 'This file is too large.',
};

/** One readable sentence for the user. The API explains its own refusals in "detail". */
function toMessage(error: any): string {
  if (!error.response) {
    return 'Adopet cannot be reached. Check your connection and try again.';
  }
  const { data, status } = error.response;
  const known = status < 500 && (data?.detail ?? MESSAGES[status]);
  return known || 'Something went wrong on our side. Please try again.';
}

function createClient() {
  const client = new RequestClient({
    baseURL: `${apiURL}/v1`,
    // Lists are sent as traits=CALM&traits=SHY, the form Spring reads.
    paramsSerializer: 'repeat',
    timeout: 15_000,
    withCredentials: true,
  });
  client.addResponseInterceptor({
    fulfilled: (response) => response.data,
    rejected: (error) => {
      error.message = toMessage(error);
      throw error;
    },
  });
  return client;
}

/** For signing in and out. The caller shows the error. */
export const authClient = createClient();

/** For everything else: keeps the session alive and shows errors as a message. */
export const requestClient = createClient();

let renewing: null | Promise<unknown> = null;

/** Requests that fail at the same time share one renewal. */
function renewSession() {
  renewing ??= refreshApi().finally(() => {
    renewing = null;
  });
  return renewing;
}

// 401 means that the access token (15 minutes) has expired: get a new one and send the request again.
requestClient.addResponseInterceptor({
  rejected: async (error) => {
    if (error.response?.status !== 401 || error.config.sentAgain) {
      throw error;
    }
    try {
      await renewSession();
    } catch (renewError: any) {
      if (renewError.response?.status === 401) {
        renewError.message = 'Your session has ended. Please sign in again.';
        await useAuthStore().endSession();
      }
      throw renewError;
    }
    const again = { ...error.config, sentAgain: true };
    return requestClient.request(again.url, again);
  },
});

requestClient.addResponseInterceptor({
  rejected: (error) => {
    if (!error.shown) {
      error.shown = true;
      ElMessage.error({ grouping: true, message: error.message });
    }
    throw error;
  },
});
