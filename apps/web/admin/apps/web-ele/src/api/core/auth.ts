import { authClient } from '#/api/request';

export namespace AuthApi {
  /** The signed-in user. Shelter staff have a shelter, super admins do not. */
  export interface Me {
    email: string;
    id: string;
    name: string;
    role: 'ADMIN' | 'ADOPTER' | 'STAFF';
    shelterId: null | string;
    shelterName: null | string;
  }

  export interface LoginParams {
    email: string;
    password: string;
  }
}

/** Only for staff and super admins; an adopter gets 401. */
export function loginApi(data: AuthApi.LoginParams) {
  return authClient.post<AuthApi.Me>('/auth/console/login', data);
}

/** Gets a new access token. 401 when nobody is signed in. */
export function refreshApi() {
  return authClient.post<AuthApi.Me>('/auth/refresh');
}

export function logoutApi() {
  return authClient.post<void>('/auth/logout');
}
