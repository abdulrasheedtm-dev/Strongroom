import { describe, expect, it } from 'vitest';
import { parseLiveNotification } from './parse';

const valid = {
  notificationId: 25,
  userId: 2,
  referenceId: 10,
  type: 'TRANSFER_RECEIVED',
  message: 'You successfully received 102.00',
  createdAt: '2026-11-07T16:04:50.262316',
};

describe('parseLiveNotification', () => {
  it('accepts a well formed frame', () => {
    expect(parseLiveNotification(JSON.stringify(valid))).toEqual(valid);
  });

  it('accepts the older transferId field', () => {
    const { referenceId, ...rest } = valid;
    expect(parseLiveNotification(JSON.stringify({ ...rest, transferId: referenceId }))?.referenceId).toBe(10);
  });

  it('rejects unknown types, missing fields and bad JSON', () => {
    expect(parseLiveNotification(JSON.stringify({ ...valid, type: 'SOMETHING_ELSE' }))).toBeNull();
    expect(parseLiveNotification(JSON.stringify({ notificationId: 1 }))).toBeNull();
    expect(parseLiveNotification('not json')).toBeNull();
  });
});
