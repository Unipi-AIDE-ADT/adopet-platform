export const Role = {
  STAFF: 'STAFF',
  ADMIN: 'ADMIN',
} as const;

/** What the console calls each role, and the page it opens first. */
export const ROLES: Record<string, { homePath: string; label: string }> = {
  [Role.STAFF]: { homePath: '/dashboard', label: 'Shelter admin' },
  [Role.ADMIN]: { homePath: '/analytics', label: 'Super admin' },
};
