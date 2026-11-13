import { describe, expect, it } from 'vitest';
import { decodeJwt, normalizeRole } from './jwt';

function encode(value: unknown): string {
  return btoa(JSON.stringify(value)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

function makeToken(payload: Record<string, unknown>): string {
  return `${encode({ alg: 'HS256' })}.${encode(payload)}.signature`;
}

describe('decodeJwt', () => {
  it('reads sub, role and exp', () => {
    const claims = decodeJwt(makeToken({ sub: '7', role: 'CUSTOMER', exp: 1_800_000_000 }));
    expect(claims).toEqual({ sub: '7', role: 'CUSTOMER', exp: 1_800_000_000 });
  });

  it('returns null for malformed tokens', () => {
    expect(decodeJwt('not-a-token')).toBeNull();
    expect(decodeJwt(makeToken({ role: 'ADMIN' }))).toBeNull();
  });
});

describe('normalizeRole', () => {
  it('accepts plain and prefixed roles', () => {
    expect(normalizeRole('ADMIN')).toBe('ADMIN');
    expect(normalizeRole('ROLE_CUSTOMER')).toBe('CUSTOMER');
  });

  it('rejects anything else', () => {
    expect(normalizeRole('SUPERUSER')).toBeNull();
    expect(normalizeRole(null)).toBeNull();
  });
});
