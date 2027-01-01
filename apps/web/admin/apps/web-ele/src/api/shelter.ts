import { requestClient } from '#/api/request';

export namespace ShelterApi {
  export type Species = 'BIRD' | 'CAT' | 'DOG' | 'OTHER' | 'RABBIT';

  export interface Shelter {
    address: null | {
      city: null | string;
      country: null | string;
      province: null | string;
      street: null | string;
      zipCode: null | string;
    };
    capacity: number;
    contact: null | {
      email: null | string;
      phone: null | string;
      website: null | string;
    };
    id: string;
    lat: null | number;
    lng: null | number;
    name: string;
    speciesAccepted: Species[];
  }

  /** A row of the super admin's list. occupancy: 0.48 means that 48% of the places are taken. */
  export interface AdminShelter {
    inShelter: number;
    occupancy: number;
    shelter: Shelter;
    staff: { email: string; id: string; name: string }[];
  }

  export interface Input {
    address: NonNullable<Shelter['address']>;
    capacity: number;
    contact: NonNullable<Shelter['contact']>;
    latitude: number;
    longitude: number;
    name: string;
    speciesAccepted: Species[];
  }
}

export function getShelterApi(id: string) {
  return requestClient.get<ShelterApi.Shelter>(
    `/shelters/${encodeURIComponent(id)}`,
  );
}

/** All shelters, for super admins. */
export function getAdminSheltersApi() {
  return requestClient.get<ShelterApi.AdminShelter[]>('/admin/shelters');
}

export function createShelterApi(input: ShelterApi.Input) {
  return requestClient.post<ShelterApi.Shelter>('/admin/shelters', input);
}

export function updateShelterApi(id: string, input: ShelterApi.Input) {
  return requestClient.put<ShelterApi.Shelter>(
    `/admin/shelters/${encodeURIComponent(id)}`,
    input,
  );
}
