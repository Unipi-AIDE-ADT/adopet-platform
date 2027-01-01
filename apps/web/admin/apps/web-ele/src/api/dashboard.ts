import type { AnimalApi } from './animal';

import { requestClient } from '#/api/request';

export namespace DashboardApi {
  /** occupancy: 0.48 means that 48% of the places are taken. */
  export interface Figures {
    adoptedAnimals: number;
    adoptionsThisMonth: number;
    availableAnimals: number;
    averageStayDays: null | number;
    capacity: number;
    closedAnimals: number;
    incompleteListings: number;
    occupancy: number;
    pendingApplications: number;
    reservedAnimals: number;
  }

  export interface IncompleteListing {
    animal: AnimalApi.Summary;
    descriptionMissing: boolean;
    photoMissing: boolean;
  }

  export interface OverlookedAnimal {
    animal: AnimalApi.Summary;
    daysInShelter: null | number;
    favorites: number;
  }
}

export function getDashboardApi() {
  return requestClient.get<DashboardApi.Figures>('/staff/dashboard');
}

/** Available animals without a photo or a description. */
export function getIncompleteListingsApi(limit: number) {
  return requestClient.get<DashboardApi.IncompleteListing[]>(
    '/staff/dashboard/incomplete-listings',
    { params: { limit } },
  );
}

/** Available animals that few adopters saved. */
export function getOverlookedAnimalsApi(limit: number) {
  return requestClient.get<DashboardApi.OverlookedAnimal[]>(
    '/staff/animals/overlooked',
    { params: { limit } },
  );
}
