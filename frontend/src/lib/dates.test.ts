import { describe, expect, it } from 'vitest';
import { formatClock, formatCountdown, formatDateTime, formatEventStamp, greeting } from './dates';

describe('dates', () => {
  it('shows a dash for missing or invalid values', () => {
    expect(formatDateTime(null)).toBe('\u2014');
    expect(formatClock('nonsense')).toBe('\u2014');
  });

  it('reads server timestamps with microseconds', () => {
    expect(formatClock('2026-11-06T12:27:39.627111')).toBe('12:27:39');
  });

  it('formats countdowns', () => {
    expect(formatCountdown(599)).toBe('09:59');
    expect(formatCountdown(-4)).toBe('00:00');
  });

  it('greets by time of day', () => {
    expect(greeting(new Date(2026, 10, 10, 8))).toBe('Good morning');
    expect(greeting(new Date(2026, 10, 10, 14))).toBe('Good afternoon');
    expect(greeting(new Date(2026, 10, 10, 21))).toBe('Good evening');
  });

  it('labels event stamps with the date, and Today or Yesterday when it applies', () => {
    const now = new Date(2026, 10, 12, 15, 0, 0);
    expect(formatEventStamp('2026-11-12T09:15:03.100000', now)).toEqual({ date: '12 Nov', time: '09:15:03', relative: 'Today' });
    expect(formatEventStamp('2026-11-11T23:59:59.000000', now)).toEqual({ date: '11 Nov', time: '23:59:59', relative: 'Yesterday' });
    expect(formatEventStamp('2026-11-09T08:00:00.000000', now)).toEqual({ date: '9 Nov', time: '08:00:00', relative: null });
  });

  it('adds the year for events from another year and tolerates bad input', () => {
    const now = new Date(2026, 0, 3, 10, 0, 0);
    expect(formatEventStamp('2025-12-31T22:00:00.000000', now)?.date).toBe('31 Dec 2025');
    expect(formatEventStamp(null, now)).toBeNull();
    expect(formatEventStamp('nonsense', now)).toBeNull();
  });
});
