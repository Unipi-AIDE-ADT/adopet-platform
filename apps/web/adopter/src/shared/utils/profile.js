/** A home profile that forms can edit: every field exists, also when the API has none yet. */
export function toForm(profile) {
  return {
    city: profile?.city ?? '',
    housing: { type: null, areaSqm: null, hasGarden: false, isRented: false, ...profile?.housing },
    household: {
      hasChildren: profile?.household?.hasChildren ?? false,
      otherPets: [...(profile?.household?.otherPets ?? [])],
    },
    experience: profile?.experience ?? null,
    hoursAwayDaily: profile?.hoursAwayDaily ?? 6,
    preferences: {
      species: [...(profile?.preferences?.species ?? [])],
      sizes: [...(profile?.preferences?.sizes ?? [])],
      minAgeMonths: profile?.preferences?.minAgeMonths ?? null,
      maxAgeMonths: profile?.preferences?.maxAgeMonths ?? null,
      traits: [...(profile?.preferences?.traits ?? [])],
    },
  }
}

// An emptied number field holds "", which the API does not accept as a number.
const numberOrNull = (value) => (value === '' ? null : value)

/** The form in the shape of the API's ProfileRequest. */
export function toRequest(form) {
  return {
    ...form,
    preferences: {
      ...form.preferences,
      minAgeMonths: numberOrNull(form.preferences.minAgeMonths),
      maxAgeMonths: numberOrNull(form.preferences.maxAgeMonths),
    },
  }
}
