import { describe, expect, it } from 'vitest';
import type { LedgerRow } from '../api/types';
import { describeEntry } from './ledger';

const base: LedgerRow = {
  ledgerId: 1,
  depositId: null,
  transferId: 1,
  accountNumber: 'SR1',
  entryType: 'DEBIT',
  amount: 10,
  senderAccountNumber: 'SR1',
  receiverAccountNumber: 'SR2',
  createdAt: null,
};

describe('describeEntry', () => {
  it('labels outgoing transfers with the receiver', () => {
    expect(describeEntry(base)).toEqual({ label: 'Transfer out', counterparty: 'SR2' });
  });

  it('labels incoming transfers with the sender', () => {
    expect(describeEntry({ ...base, entryType: 'CREDIT', accountNumber: 'SR2' })).toEqual({
      label: 'Transfer in',
      counterparty: 'SR1',
    });
  });

  it('labels deposits', () => {
    expect(describeEntry({ ...base, depositId: 5, transferId: null, entryType: 'CREDIT' })).toEqual({
      label: 'Deposit',
      counterparty: null,
    });
  });
});
