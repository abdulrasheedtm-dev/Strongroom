import type { LedgerRow } from '../api/types';

export interface EntryDescription {
  label: string;
  counterparty: string | null;
}

export function describeEntry(row: LedgerRow): EntryDescription {
  if (row.depositId !== null) return { label: 'Deposit', counterparty: null };
  if (row.entryType === 'CREDIT') return { label: 'Transfer in', counterparty: row.senderAccountNumber };
  return { label: 'Transfer out', counterparty: row.receiverAccountNumber };
}
