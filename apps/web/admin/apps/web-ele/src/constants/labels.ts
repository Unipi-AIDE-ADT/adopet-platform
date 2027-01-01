/** How the console writes the API's codes. */
export const SPECIES: Record<string, string> = {
  DOG: 'Dog',
  CAT: 'Cat',
  RABBIT: 'Rabbit',
  BIRD: 'Bird',
  OTHER: 'Other',
};

export const SEXES: Record<string, string> = {
  FEMALE: 'Female',
  MALE: 'Male',
  UNKNOWN: 'Unknown',
};

export const SIZES: Record<string, string> = {
  SMALL: 'Small',
  MEDIUM: 'Medium',
  LARGE: 'Large',
};

export const EXPERIENCE: Record<string, string> = {
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  EXPERT: 'Expert',
};

export const TRAITS: Record<string, string> = {
  GOOD_WITH_CHILDREN: 'Good with children',
  GOOD_WITH_PETS: 'Good with other pets',
  APARTMENT_FRIENDLY: 'Apartment friendly',
  HOUSE_TRAINED: 'House trained',
  AFFECTIONATE: 'Affectionate',
  CALM: 'Calm',
  ENERGETIC: 'Energetic',
  INDEPENDENT: 'Independent',
  PLAYFUL: 'Playful',
  SHY: 'Shy',
};

type TagType = 'danger' | 'info' | 'primary' | 'success' | 'warning';

/** type is the colour of the tag. */
export const ANIMAL_STATUS: Record<string, { label: string; type: TagType }> = {
  AVAILABLE: { label: 'Available', type: 'success' },
  RESERVED: { label: 'Reserved', type: 'warning' },
  ADOPTED: { label: 'Adopted', type: 'primary' },
  CLOSED: { label: 'Closed', type: 'info' },
};

/** Suggestions for text fields: the usual values in shelter data. Other text is allowed. */
export const INTAKE_TYPES = [
  'Stray',
  'Owner Surrender',
  'Public Assist',
  'Abandoned',
];

export const INTAKE_CONDITIONS = [
  'Normal',
  'Injured',
  'Sick',
  'Nursing',
  'Neonatal',
  'Aged',
];

/** Without "Adoption": approving an application records it. */
export const OUTCOME_TYPES = [
  'Transfer',
  'Return to Owner',
  'Euthanasia',
  'Died',
  'Missing',
];

export const MEDICAL_TYPES = [
  'Vaccination',
  'Checkup',
  'Surgery',
  'Dental',
  'Microchip',
];

export const HOUSING: Record<string, string> = {
  APARTMENT: 'Apartment',
  HOUSE: 'House',
};

export const APPLICATION_STATUS: Record<
  string,
  { label: string; type: TagType }
> = {
  PENDING: { label: 'Waiting for review', type: 'warning' },
  APPROVED: { label: 'Approved', type: 'success' },
  REJECTED: { label: 'Rejected', type: 'danger' },
  WITHDRAWN: { label: 'Withdrawn', type: 'info' },
};
