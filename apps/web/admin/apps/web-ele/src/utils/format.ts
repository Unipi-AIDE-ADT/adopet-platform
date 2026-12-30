export function plural(count: number, word: string) {
  return `${count} ${word}${count === 1 ? '' : 's'}`;
}

/** 5 → "5 months", 30 → "2 years" */
export function formatAge(months: null | number) {
  if (months === null) return 'Unknown';
  return months < 12
    ? plural(months, 'month')
    : plural(Math.floor(months / 12), 'year');
}

/** "2026-11-03T09:00:00Z" → "3 Nov 2026" */
export function formatDate(date: null | string) {
  if (!date) return 'No date';
  return new Date(date).toLocaleDateString('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}
