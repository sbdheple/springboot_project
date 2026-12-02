export type Role = 'employee' | 'admin';

export function isJwtExpired(token: string, nowSeconds = Math.floor(Date.now() / 1000)): boolean {
  try {
    const payload = token.split('.')[1];
    if (!payload) return true;
    const decoded = JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/'))) as { exp?: number };
    return typeof decoded.exp !== 'number' || decoded.exp <= nowSeconds;
  } catch {
    return true;
  }
}

export function canAccessAdmin(role: Role | undefined): boolean {
  return role === 'admin';
}

export function validateShoutout(message: string, recipientIds: string[]): string | null {
  if (message.trim().length < 10) return 'Message must be at least 10 characters.';
  if (message.trim().length > 1000) return 'Message must be 1000 characters or fewer.';
  if (recipientIds.length === 0) return 'Select at least one teammate.';
  return null;
}

export function countReactionTypes(types: string[]) {
  return types.reduce<Record<string, number>>((counts, type) => ({ ...counts, [type]: (counts[type] ?? 0) + 1 }), {});
}
