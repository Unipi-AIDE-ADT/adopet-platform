import { TRAITS } from './constants'

function plural(count, word) {
  return `${count} ${word}${count === 1 ? '' : 's'}`
}

/** 5 → "5 months", 30 → "2 years" */
export function formatAge(months) {
  if (months == null) return 'Age unknown'
  return months < 12 ? plural(months, 'month') : plural(Math.floor(months / 12), 'year')
}

/** 3.42 → "3.4 km", 27.8 → "28 km" */
export function formatDistance(km) {
  return km < 10 ? `${km.toFixed(1)} km` : `${Math.round(km).toLocaleString('en-GB')} km`
}

/** 1204 → "1,204 animals" */
export function formatAnimalCount(count) {
  return `${count.toLocaleString('en-GB')} ${count === 1 ? 'animal' : 'animals'}`
}

/** "2026-11-03T09:00:00Z" → "3 Nov 2026" */
export function formatDate(isoDate) {
  if (!isoDate) return 'No date'
  return new Date(isoDate).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })
}

/** ["You prefer CALM", "You prefer SHY"] → "You prefer calm, shy" */
export function formatReasons(reasons) {
  const groups = new Map()    // text before the trait → traits
  for (const reason of reasons) {
    const code = reason.match(/[A-Z_]+$/)?.[0]
    const trait = TRAITS[code]
    const text = trait ? reason.slice(0, -code.length).trim() : reason
    groups.set(text, [...(groups.get(text) ?? []), ...(trait ? [trait.toLowerCase()] : [])])
  }
  return [...groups].map(([text, traits]) => [text, traits.join(', ')].filter(Boolean).join(' ')).join(' · ')
}
