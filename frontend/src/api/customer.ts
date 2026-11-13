import {http} from './http';
import type {Account, AppNotification, LedgerRow, Page, TransferRequest, TransferResult} from './types';

export function listAccounts(page = 0, size = 100): Promise<Page<Account>> {
    return http.get<Page<Account>>(`/api/customer/v1/accounts?page=${page}&size=${size}`);
}

export function openAccount(): Promise<Account> {
    return http.post<Account>('/api/customer/v1/accounts');
}

export function listLedger(page = 0, size = 20): Promise<Page<LedgerRow>> {
    return http.get<Page<LedgerRow>>(`/api/customer/v1/transactions?page=${page}&size=${size}`);
}

export function listLedgerForAccount(accountNumber: string, page = 0, size = 20): Promise<Page<LedgerRow>> {
    return http.get<Page<LedgerRow>>(
        `/api/customer/v1/transactions/${encodeURIComponent(accountNumber)}?page=${page}&size=${size}`,
    );
}

export function listNotifications(page = 0, size = 20): Promise<Page<AppNotification>> {
    return http.get<Page<AppNotification>>(`/api/customer/v1/notifications?page=${page}&size=${size}`);
}

export function markNotificationRead(notificationId: number): Promise<unknown> {
    return http.patch<unknown>(`/api/customer/v1/notifications/${notificationId}/read`);
}

export function postTransfer(request: TransferRequest, idempotencyKey: string): Promise<TransferResult> {
    return http.post<TransferResult>('/api/customer/v1/transfer', request, {
        headers: {'Idempotency-Key': idempotencyKey},
    });
}
