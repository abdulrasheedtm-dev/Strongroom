import { describe, expect, it } from 'vitest';
import { isPasswordValid } from './validation';

describe('isPasswordValid', () => {
  it('accepts a password that meets every rule', () => {
    expect(isPasswordValid('Str0ng!pass')).toBe(true);
  });

  it('rejects passwords that miss a rule', () => {
    expect(isPasswordValid('short1!A')).toBe(true);
    expect(isPasswordValid('Sh0rt!')).toBe(false);
    expect(isPasswordValid('nouppercase1!')).toBe(false);
    expect(isPasswordValid('NOLOWERCASE1!')).toBe(false);
    expect(isPasswordValid('NoDigitsHere!')).toBe(false);
    expect(isPasswordValid('NoSymbols123A')).toBe(false);
  });

  it('rejects passwords longer than 72 characters', () => {
    expect(isPasswordValid(`Aa1!${'x'.repeat(70)}`)).toBe(false);
  });
});
