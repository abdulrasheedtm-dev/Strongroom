export interface LoginResponse {
  email: string;
  accessToken: string;
  refreshToken: string;
}

export interface Page<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export type AccountStatus = 'ACTIVE' | 'BLOCKED' | 'CLOSED';

export interface Account {
  id: number;
  accountNumber: string;
  balance: number;
  status: AccountStatus;
  createdAt: string;
}

export interface Profile {
  id: number;
  email: string;
}

export interface TransferRequest {
  senderAccountNumber: string;
  receiverAccountNumber: string;
  amount: number;
}

export interface TransferResult {
  transferId: number;
  senderAccountNumber: string;
  receiverAccountNumber: string;
  amount: number;
  createdAt: string;
}

export type EntryType = 'CREDIT' | 'DEBIT';

export interface LedgerRow {
  ledgerId: number;
  depositId: number | null;
  transferId: number | null;
  accountNumber: string;
  entryType: EntryType;
  amount: number;
  senderAccountNumber: string | null;
  receiverAccountNumber: string | null;
  createdAt: string | null;
}

export type NotificationType = 'TRANSFER_SENT' | 'TRANSFER_RECEIVED' | 'DEPOSIT_COMPLETED';

export interface AppNotification {
  notificationId: number;
  referenceId: number;
  type: NotificationType;
  message: string;
  isRead: boolean;
  createdAt: string;
}

export interface LiveNotification {
  notificationId: number;
  userId: number;
  referenceId: number;
  type: NotificationType;
  message: string;
  createdAt: string;
}

export interface AdminCustomer {
  id: number;
  email: string;
  isEnabled: boolean;
}

export interface DepositRequest {
  amount: number;
  fundingReference: string;
}

export interface DepositResult {
  depositId: number;
  accountNumber: string;
  amount: number;
  createdAt: string;
}

export interface OutboxStats {
  published: number;
  unpublished: number;
}
