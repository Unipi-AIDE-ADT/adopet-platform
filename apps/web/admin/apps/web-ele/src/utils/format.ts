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

/** "2026-11-03T09:00:00Z" → "3 days ago" */
export function formatAgo(date: string) {
  const hours = Math.floor((Date.now() - new Date(date).getTime()) / 3_600_000);
  if (hours < 1) return 'Less than an hour ago';
  return hours < 48
    ? `${plural(hours, 'hour')} ago`
    : `${plural(Math.floor(hours / 24), 'day')} ago`;
}

/** "2026-11" → "Nov 2026" */
export function formatMonth(month: string) {
  return new Date(`${month}-01T00:00:00Z`).toLocaleDateString('en-GB', {
    month: 'short',
    timeZone: 'UTC',
    year: 'numeric',
  });
}

/** 1204 → "1,204" */
export function formatNumber(value: number) {
  return value.toLocaleString('en-GB');
}
