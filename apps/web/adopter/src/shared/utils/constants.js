// The API's fixed lists (its Java enums) with the words shown to users. Keep both in step.

export const SPECIES = {
  DOG: 'Dog',
  CAT: 'Cat',
  RABBIT: 'Rabbit',
  BIRD: 'Bird',
  OTHER: 'Other',
}

export const SIZES = {
  SMALL: 'Small',
  MEDIUM: 'Medium',
  LARGE: 'Large',
}

export const TRAITS = {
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
}

export const ANIMAL_STATUS = {
  AVAILABLE: 'Available',
  RESERVED: 'Reserved',
  ADOPTED: 'Adopted',
  CLOSED: 'Closed',
}

export const SEXES = {
  MALE: 'Male',
  FEMALE: 'Female',
  UNKNOWN: 'Unknown',
}

export const EXPERIENCE_LEVELS = {
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  EXPERT: 'Expert',
}

export const HOUSING_TYPES = {
  APARTMENT: 'Apartment',
  HOUSE: 'House',
}

export const APPLICATION_STATUS = {
  PENDING: 'In review',
  APPROVED: 'Approved',
  REJECTED: 'Not approved',
  WITHDRAWN: 'Withdrawn',
}

/** Animals in these states accept applications. */
export const ADOPTABLE = ['AVAILABLE', 'RESERVED']

export const VISIT_TIMES = {
  WEEKDAY_MORNING: 'Weekday mornings',
  WEEKDAY_EVENING: 'Weekday evenings',
  SATURDAY: 'Saturdays',
  SUNDAY: 'Sundays',
}
