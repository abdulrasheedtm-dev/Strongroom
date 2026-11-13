import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { clearTokens, getAccessToken, onSessionEnded, setTokens } from '../session/tokens';
import { ApiError } from './ApiError';
import { request } from './http';

function json(status: number, body: unknown): Response {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } });
}

function authHeader(init?: RequestInit): string | undefined {
  const headers = init?.headers as Record<string, string> | undefined;
  return headers?.Authorization;
}

describe('request', () => {
  beforeEach(() => {
    clearTokens();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('refreshes once when several calls hit a 401 together', async () => {
    let refreshCalls = 0;
    vi.stubGlobal(
      'fetch',
      vi.fn(async (url: string, init?: RequestInit) => {
        if (String(url).endsWith('/api/auth/v1/refresh')) {
          refreshCalls += 1;
          return json(200, { email: 'a@b.co', accessToken: 'new-access', refreshToken: 'new-refresh' });
        }
        if (authHeader(init) === 'Bearer new-access') return json(200, { ok: true });
        return new Response(null, { status: 401 });
      }),
    );
    setTokens('old-access', 'old-refresh');

    const results = await Promise.all([
      request<{ ok: boolean }>('/api/customer/v1/me'),
      request<{ ok: boolean }>('/api/customer/v1/accounts'),
      request<{ ok: boolean }>('/api/customer/v1/notifications'),
    ]);

    expect(results.every((result) => result.ok)).toBe(true);
    expect(refreshCalls).toBe(1);
    expect(getAccessToken()).toBe('new-access');
  });

  it('ends the session when the refresh token is rejected', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (url: string) => {
        if (String(url).endsWith('/api/auth/v1/refresh')) {
          return json(401, { status: 401, error: 'Unauthorized', message: 'Your session is no longer available. Please sign in again' });
        }
        return new Response(null, { status: 401 });
      }),
    );
    const reasons: string[] = [];
    const stop = onSessionEnded((reason) => {
      reasons.push(reason);
    });
    setTokens('old-access', 'old-refresh');

    await expect(request('/api/customer/v1/me')).rejects.toBeInstanceOf(ApiError);

    stop();
    expect(reasons).toEqual(['expired']);
    expect(getAccessToken()).toBeNull();
  });

  it('does not try to refresh when an unauthenticated call is rejected', async () => {
    const fetchMock = vi.fn(async () => json(401, { status: 401, error: 'Unauthorized', message: 'Invalid email or password' }));
    vi.stubGlobal('fetch', fetchMock);

    await expect(request('/api/auth/v1/login', { method: 'POST', body: {}, auth: false })).rejects.toMatchObject({
      status: 401,
      message: 'Invalid email or password',
    });
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });
});
