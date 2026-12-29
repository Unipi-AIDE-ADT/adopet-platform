/** A round picture with the user's initials: the API has no profile pictures. */
export function initialsAvatar(name: string) {
  const words = name.trim().split(/\s+/);
  const letters = [words[0], words.length > 1 ? words.at(-1) : '']
    .map((word) => [...(word ?? '')][0] ?? '')
    .join('')
    .toUpperCase()
    .replaceAll(/[<&]/g, '');
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="#5f6f84"/><text x="20" y="21" fill="#fff" font-family="sans-serif" font-size="15" font-weight="600" text-anchor="middle" dominant-baseline="middle">${letters}</text></svg>`;
  return `data:image/svg+xml,${encodeURIComponent(svg)}`;
}
