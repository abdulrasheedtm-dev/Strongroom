import {http} from './http';
import type {Account, AccountStatus, AdminCustomer, DepositRequest, DepositResult, OutboxStats, Page} from './types';

export function listCustomers(page = 0, size = 20): Promise<Page<AdminCustomer>> {
    return http.get<Page<AdminCustomer>>(`/api/admin/v1/customers?page=${page}&size=${size}`);
}

export async function findCustomer(userId: number): Promise<AdminCustomer | null> {
    for (let page = 0; page < 20; page += 1) {
        const result = await listCustomers(page, 100);
        const match = result.content.find((customer) => customer.id === userId);
        if (match) return match;
        if (result.last) return null;
    }
    return null;
}

export function setCustomerEnabled(userId: number, enabled: boolean): Promise<unknown> {
    return http.patch<unknown>(`/api/admin/v1/customers/${userId}/status`, {enabled});
}

export function listCustomerAccounts(userId: number, page = 0, size = 100): Promise<Page<Account>> {
    return http.get<Page<Account>>(`/api/admin/v1/customers/${userId}/accounts?page=${page}&size=${size}`);
}

export function setAccountStatus(accountId: number, status: AccountStatus): Promise<unknown> {
    return http.patch<unknown>(`/api/admin/v1/accounts/${accountId}/status`, {status});
}

export function depositToAccount(accountId: number, request: DepositRequest, idempotencyKey: string): Promise<DepositResult> {
    return http.post<DepositResult>(`/api/admin/v1/accounts/${accountId}/deposits`, request, {
        headers: {'Idempotency-Key': idempotencyKey},
    });
}

export function createAdmin(email: string, password: string): Promise<null> {
    return http.post<null>('/api/admin/v1/admins', {email, password});
}

export function eventStats(): Promise<OutboxStats> {
    return http.get<OutboxStats>('/api/admin/v1/event/stats');
}
