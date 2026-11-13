import {endSession, getAccessToken, getRefreshToken, setTokens} from '../session/tokens';
import {ApiError} from './ApiError';
import type {LoginResponse} from './types';

const BASE_URL = (import.meta.env.VITE_API_URL ?? 'http://localhost:8080').replace(/\/+$/, '');

export interface RequestOptions {
    method?: 'GET' | 'POST' | 'PATCH' | 'DELETE';
    body?: unknown;
    headers?: Record<string, string>;
    auth?: boolean;
    signal?: AbortSignal;
}

function fallbackMessage(status: number): string {
    if (status === 401) return 'Your session is not valid. Please sign in again.';
    if (status === 403) return "You don't have access to this.";
    if (status === 404) return 'We could not find what you asked for.';
    if (status === 429) return 'Too many requests. Please try again shortly.';
    return 'Something went wrong. Please try again.';
}

async function send(path: string, options: RequestOptions, token: string | null): Promise<Response> {
    const headers: Record<string, string> = {Accept: 'application/json', ...options.headers};
    if (options.body !== undefined) headers['Content-Type'] = 'application/json';
    if (token) headers.Authorization = `Bearer ${token}`;
    try {
        return await fetch(`${BASE_URL}${path}`, {
            method: options.method ?? 'GET',
            headers,
            body: options.body === undefined ? undefined : JSON.stringify(options.body),
            signal: options.signal,
        });
    } catch (error) {
        if (error instanceof DOMException && error.name === 'AbortError') throw error;
        throw new ApiError(0, 'Network Error', "Can't reach the server. Check your connection and try again.");
    }
}

async function parseBody(response: Response): Promise<unknown> {
    const text = await response.text();
    if (!text) return null;
    try {
        return JSON.parse(text);
    } catch {
        return null;
    }
}

function toApiError(response: Response, body: unknown): ApiError {
    const record = body !== null && typeof body === 'object' ? (body as Record<string, unknown>) : {};
    const title = typeof record.error === 'string' ? record.error : response.statusText || 'Error';
    const message = typeof record.message === 'string' ? record.message : fallbackMessage(response.status);
    const retryAfter = Number(response.headers.get('Retry-After'));
    return new ApiError(response.status, title, message, Number.isFinite(retryAfter) && retryAfter > 0 ? retryAfter : null);
}

async function execute<T>(path: string, options: RequestOptions, token: string | null): Promise<T> {
    const response = await send(path, options, token);
    const body = await parseBody(response);
    if (!response.ok) throw toApiError(response, body);
    return body as T;
}

let refreshInFlight: Promise<LoginResponse> | null = null;

async function performRefresh(): Promise<LoginResponse> {
    const refreshToken = getRefreshToken();
    if (!refreshToken) {
        endSession('expired');
        throw new ApiError(401, 'Unauthorized', 'Your session has ended. Please sign in again.');
    }
    try {
        const tokens = await execute<LoginResponse>('/api/auth/v1/refresh', {
            method: 'POST',
            body: {refreshToken}
        }, null);
        setTokens(tokens.accessToken, tokens.refreshToken);
        return tokens;
    } catch (error) {
        if (error instanceof ApiError) {
            if (error.status === 403) endSession('deactivated');
            else if (error.status === 401 || error.status === 400 || error.status === 404) endSession('expired');
        }
        throw error;
    }
}

export function refreshSession(): Promise<LoginResponse> {
    if (!refreshInFlight) {
        refreshInFlight = performRefresh().finally(() => {
            refreshInFlight = null;
        });
    }
    return refreshInFlight;
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
    if (options.auth === false) return execute<T>(path, options, null);

    const tokenUsed = getAccessToken();
    try {
        return await execute<T>(path, options, tokenUsed);
    } catch (error) {
        if (!(error instanceof ApiError) || error.status !== 401) throw error;
        const current = getAccessToken();
        let nextToken: string;
        if (current && current !== tokenUsed) {
            nextToken = current;
        } else {
            if (!getRefreshToken()) {
                endSession('expired');
                throw error;
            }
            nextToken = (await refreshSession()).accessToken;
        }

        try {
            return await execute<T>(path, options, nextToken);
        } catch (retryError) {
            if (retryError instanceof ApiError && retryError.status === 401) endSession('expired');
            throw retryError;
        }
    }
}

type CallOptions = Omit<RequestOptions, 'method' | 'body'>;

export const http = {
    get: <T>(path: string, options?: CallOptions) => request<T>(path, {...options, method: 'GET'}),
    post: <T>(path: string, body?: unknown, options?: CallOptions) => request<T>(path, {
        ...options,
        method: 'POST',
        body
    }),
    patch: <T>(path: string, body?: unknown, options?: CallOptions) => request<T>(path, {
        ...options,
        method: 'PATCH',
        body
    }),
};
