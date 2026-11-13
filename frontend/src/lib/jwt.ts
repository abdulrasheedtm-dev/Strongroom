export type Role = 'CUSTOMER' | 'ADMIN';

export interface JwtClaims {
    sub: string;
    role: string | null;
    exp: number;
}

export function decodeJwt(token: string): JwtClaims | null {
    try {
        const payloadPart = token.split('.')[1];
        if (!payloadPart) return null;
        const base64 = payloadPart.replace(/-/g, '+').replace(/_/g, '/');
        const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
        const data: unknown = JSON.parse(atob(padded));
        if (typeof data !== 'object' || data === null) return null;
        const record = data as Record<string, unknown>;
        const sub = record.sub;
        const exp = record.exp;
        if (typeof sub !== 'string' || typeof exp !== 'number') return null;
        return {sub, role: typeof record.role === 'string' ? record.role : null, exp};
    } catch {
        return null;
    }
}

export function normalizeRole(raw: string | null): Role | null {
    if (!raw) return null;
    const value = raw.replace(/^ROLE_/, '').toUpperCase();
    return value === 'CUSTOMER' || value === 'ADMIN' ? value : null;
}
