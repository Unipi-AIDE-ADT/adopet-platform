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
}

export function getShelterApi(id: string) {
  return requestClient.get<ShelterApi.Shelter>(
    `/shelters/${encodeURIComponent(id)}`,
  );
}
