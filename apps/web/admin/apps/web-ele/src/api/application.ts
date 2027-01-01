import type { AnimalApi } from './animal';

import { requestClient } from '#/api/request';

export namespace ApplicationApi {
  export type Status = 'APPROVED' | 'PENDING' | 'REJECTED' | 'WITHDRAWN';

  /** The animal as it was when the application was sent. */
  export interface AnimalRef {
    breed: string;
    id: string;
    name: null | string;
    photoUrl: null | string;
    species: AnimalApi.Species;
  }

  /** A row of the queue. overdue: waiting for more than 48 hours. */
  export interface QueueItem {
    adopterName: string;
    animal: AnimalRef;
    beingReviewed: boolean;
    createdAt: string;
    id: string;
    overdue: boolean;
  }

  export interface Household {
    city: null | string;
    experience: AnimalApi.Experience;
    household: { hasChildren: boolean; otherPets: null | string[] };
    housing: {
      areaSqm: number;
      hasGarden: boolean;
      isRented: boolean;
      type: 'APARTMENT' | 'HOUSE';
    };
    hoursAwayDaily: number;
  }

  export interface FitCheck {
    detail: string;
    label: string;
    ok: boolean;
  }

  /** The review screen. animal is null when it was removed. */
  export interface Review {
    adopterName: string;
    animal: AnimalApi.Summary | null;
    application: {
      animal: AnimalRef;
      createdAt: string;
      decidedAt: null | string;
      id: string;
      message: null | string;
      staffNote: null | string;
      status: Status;
    };
    fitChecks: FitCheck[];
    household: Household | null;
  }
}

const path = (id: string) => `/staff/applications/${encodeURIComponent(id)}`;

/** All applications that wait for a decision, oldest first. */
export function getQueueApi() {
  return requestClient.get<ApplicationApi.QueueItem[]>('/staff/applications');
}

/** Opens an application and reserves it: colleagues cannot open it for 5 minutes. */
export function openApplicationApi(id: string) {
  return requestClient.get<ApplicationApi.Review>(path(id));
}

/** Lets colleagues open it again. */
export function releaseApplicationApi(id: string) {
  return requestClient.post<void>(`${path(id)}/release`);
}

export function approveApplicationApi(id: string, note?: string) {
  return requestClient.post<void>(`${path(id)}/approve`, { note });
}

export function rejectApplicationApi(id: string, note: string) {
  return requestClient.post<void>(`${path(id)}/reject`, { note });
}
