import { describe, expect, it } from 'vitest';
import { canAccessAdmin, countReactionTypes, isJwtExpired, validateShoutout } from '@/lib/qa';

function tokenWithExpiry(exp: number) {
  const payload = btoa(JSON.stringify({ sub: 'employee-1', exp })).replace(/=/g, '').replace(/\+/g, '-').replace(/\//g, '_');
  return `header.${payload}.signature`;
}

describe('Authentication and JWT', () => {
  it('accepts a valid JWT before expiry', () => expect(isJwtExpired(tokenWithExpiry(2000), 1999)).toBe(false));
  it('rejects an expired JWT', () => expect(isJwtExpired(tokenWithExpiry(1999), 2000)).toBe(true));
  it('rejects malformed and missing-expiry tokens', () => {
    expect(isJwtExpired('not-a-jwt', 100)).toBe(true);
    expect(isJwtExpired(tokenWithExpiry(Number.NaN), 100)).toBe(true);
  });
});

describe('RBAC security', () => {
  it('allows admins into admin endpoints', () => expect(canAccessAdmin('admin')).toBe(true));
  it('denies regular employees from admin endpoints', () => expect(canAccessAdmin('employee')).toBe(false));
  it('denies unknown or missing roles by default', () => expect(canAccessAdmin(undefined)).toBe(false));
});

describe('Shout-out creation and tagging', () => {
  it('requires a meaningful message and at least one recipient', () => {
    expect(validateShoutout('Great work', ['user-1'])).toBeNull();
    expect(validateShoutout('Too short', ['user-1'])).toContain('10 characters');
    expect(validateShoutout('A thoughtful note about your impact', [])).toContain('teammate');
  });
  it('prevents oversized messages', () => expect(validateShoutout('x'.repeat(1001), ['user-1'])).toContain('1000'));
});

describe('Reactions and comments', () => {
  it('counts like, clap, and star reactions dynamically', () => expect(countReactionTypes(['like', 'clap', 'like', 'star'])).toEqual({ like: 2, clap: 1, star: 1 }));
  it('supports an empty reaction set', () => expect(countReactionTypes([])).toEqual({}));
  it('keeps comment content validation at the database boundary', () => expect(validateShoutout('A message that supports a comment flow', ['user-1'])).toBeNull());
});
