import type { PageResult } from './page';
import type { ShelterApi } from './shelter';

import { requestClient } from '#/api/request';

export namespace AnimalApi {
  export type Species = ShelterApi.Species;
  export type Status = 'ADOPTED' | 'AVAILABLE' | 'CLOSED' | 'RESERVED';
  export type Sex = 'FEMALE' | 'MALE' | 'UNKNOWN';
  export type Size = 'LARGE' | 'MEDIUM' | 'SMALL';
  export type Experience = 'BEGINNER' | 'EXPERT' | 'INTERMEDIATE';

  /** A row of a list. */
  export interface Summary {
    ageMonths: null | number;
    breed: string;
    id: string;
    name: null | string;
    photoUrl: null | string;
    sex: Sex;
    size: null | Size;
    species: Species;
    status: Status;
    traits: string[];
  }

  export interface Requirements {
    maxHoursAlone: null | number;
    minExperience: Experience | null;
    needsGarden: boolean;
    okWithChildren: boolean;
    okWithOtherPets: boolean;
  }

  /** What staff can edit. */
  interface Fields {
    birthDate: null | string;
    breed: string;
    color: null | string;
    description: null | string;
    name: null | string;
    neutered: boolean;
    sex: Sex;
    size: null | Size;
    species: Species;
    traits: string[];
    vaccinated: boolean;
  }

  export interface MedicalRecord {
    date: string;
    note: null | string;
    type: string;
  }

  /** One period in the shelter. outcomeDate is null while the animal is there. */
  export interface Stay {
    foundLocation: null | string;
    intakeCondition: null | string;
    intakeDate: string;
    intakeType: null | string;
    outcomeDate: null | string;
    outcomeSubtype: null | string;
    outcomeType: null | string;
  }

  export interface Photo {
    key: string;
    url: string;
  }

  /** The full record. */
  export interface Detail extends Fields {
    id: string;
    medicalRecords: MedicalRecord[];
    photos: Photo[];
    requirements: null | Requirements;
    status: Status;
    stays: Stay[];
    version: number;
  }

  export interface Intake {
    foundLocation?: string;
    intakeCondition?: string;
    intakeType: string;
  }

  /** The form: intake only for a new animal, version only when editing. */
  export interface Input extends Fields, Partial<Intake> {
    requirements: Requirements;
    version?: number;
  }

  export interface Filter {
    q?: string;
    species?: Species;
    status?: Status;
  }

  export interface Breed {
    name: string;
    species: Species;
  }
}

const path = (id: string) => `/staff/animals/${encodeURIComponent(id)}`;

export function getAnimalsApi(
  params: AnimalApi.Filter & { page: number; size: number },
) {
  return requestClient.get<PageResult<AnimalApi.Summary>>('/staff/animals', {
    params,
  });
}

export function getAnimalApi(id: string) {
  return requestClient.get<AnimalApi.Detail>(path(id));
}

export function createAnimalApi(input: AnimalApi.Input) {
  return requestClient.post<AnimalApi.Detail>('/staff/animals', input);
}

export function updateAnimalApi(id: string, input: AnimalApi.Input) {
  return requestClient.put<AnimalApi.Detail>(path(id), input);
}

export function getBreedsApi(species: AnimalApi.Species) {
  return requestClient.get<AnimalApi.Breed[]>('/breeds', {
    params: { species },
  });
}
