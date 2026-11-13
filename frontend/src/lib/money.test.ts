import { describe, expect, it } from 'vitest';
import { formatAmount, formatMoney, parseAmountInput, sumMoney } from './money';

describe('parseAmountInput', () => {
  it('accepts positive amounts with up to two decimals', () => {
    expect(parseAmountInput('100')).toBe(100);
    expect(parseAmountInput(' 12.5 ')).toBe(12.5);
    expect(parseAmountInput('0.01')).toBe(0.01);
  });

  it('rejects zero, negatives, extra decimals and text', () => {
    expect(parseAmountInput('0')).toBeNull();
    expect(parseAmountInput('-5')).toBeNull();
    expect(parseAmountInput('1.234')).toBeNull();
    expect(parseAmountInput('abc')).toBeNull();
    expect(parseAmountInput('')).toBeNull();
  });
});

describe('formatting', () => {
  it('always shows two decimals', () => {
    expect(formatMoney(1234.5)).toContain('1,234.50');
    expect(formatAmount(1234.5)).toBe('1,234.50');
  });
});

describe('sumMoney', () => {
  it('adds in paise so floating point drift does not appear', () => {
    expect(sumMoney([0.1, 0.2])).toBe(0.3);
    expect(sumMoney([])).toBe(0);
    expect(sumMoney([100000.01, 0.02])).toBe(100000.03);
  });
});
