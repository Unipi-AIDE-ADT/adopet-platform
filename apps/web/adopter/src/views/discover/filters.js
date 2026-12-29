import { SIZES, SPECIES, TRAITS } from '@/shared/utils/constants'

export const MAX_AGE = 15          // the slider's end, meaning "15 years or older"
export const MAX_DISTANCE = 100    // km

export const SORTS = {
  updated: { label: 'Recently updated', param: 'updatedAt,desc' },
  youngest: { label: 'Youngest', param: 'birthDate,desc' },
  match: { label: 'Best match' },    // its own endpoint, GET /api/v1/matches
}

export const NO_FILTERS = {
  species: null,
  breed: null,
  size: null,
  traits: [],
  minAge: 0,            // years
  maxAge: MAX_AGE,      // years
  distance: null,       // km, or null for any distance
  sort: 'updated',
}

function oneOf(options, value) {
  return Object.hasOwn(options, value ?? '') ? value : null
}

function wholeNumber(value, min, max, otherwise) {
  const number = Number(value)
  return value != null && Number.isInteger(number) && number >= min && number <= max ? number : otherwise
}

/** Address → filters. Anything unknown in the address is ignored. */
export function filtersFromQuery(query) {
  if (query.sort === 'match') return { ...NO_FILTERS, sort: 'match' }
  const species = oneOf(SPECIES, query.species)
  const minAge = wholeNumber(query.minAge, 0, MAX_AGE, 0)
  return {
    species,
    breed: species && typeof query.breed === 'string' ? query.breed : null,
    size: oneOf(SIZES, query.size),
    traits: [query.traits ?? []].flat().filter((trait) => oneOf(TRAITS, trait)),
    minAge,
    maxAge: wholeNumber(query.maxAge, minAge, MAX_AGE, MAX_AGE),
    distance: wholeNumber(query.distance, 1, MAX_DISTANCE, null),
    sort: oneOf(SORTS, query.sort) ?? 'updated',
  }
}

/** Filters → address. Filters that are not set are left out, so the address stays short. */
export function filtersToQuery(filters) {
  const query = {}
  if (filters.species) query.species = filters.species
  if (filters.species && filters.breed) query.breed = filters.breed
  if (filters.size) query.size = filters.size
  if (filters.traits.length) query.traits = filters.traits
  if (filters.minAge > 0) query.minAge = String(filters.minAge)
  if (filters.maxAge < MAX_AGE) query.maxAge = String(filters.maxAge)
  if (filters.distance) query.distance = String(filters.distance)
  if (filters.sort !== 'updated') query.sort = filters.sort
  return query
}

/**
 * The filters after a change. "Best match" ranks all animals, so choosing it clears the filters,
 * and choosing a filter ends it.
 */
export function withChanges(filters, changes) {
  if (changes.sort === 'match') return { ...NO_FILTERS, sort: 'match' }
  const next = { ...filters, ...changes }
  return next.sort === 'match' ? { ...next, sort: 'updated' } : next
}

/** Filters → parameters of GET /api/v1/animals. Axios leaves out the undefined ones. */
export function filtersToParams(filters, place) {
  const params = {
    species: filters.species ?? undefined,
    breed: filters.breed ?? undefined,
    animalSize: filters.size ?? undefined,
    traits: filters.traits,
    minAgeMonths: filters.minAge > 0 ? filters.minAge * 12 : undefined,
    // "Up to 4 years" includes 4 years and 11 months.
    maxAgeMonths: filters.maxAge < MAX_AGE ? filters.maxAge * 12 + 11 : undefined,
  }
  if (filters.distance && place) {
    // The API orders a distance search by distance.
    return { ...params, ...place, distanceKm: filters.distance }
  }
  return { ...params, sort: SORTS[filters.sort].param }
}
