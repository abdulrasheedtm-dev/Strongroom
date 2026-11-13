export type SessionEndReason = 'expired' | 'deactivated' | 'signedOut';

type TokenListener = (accessToken: string | null) => void;
type EndListener = (reason: SessionEndReason) => void;

const REFRESH_KEY = 'strongroom.refreshToken';

let accessToken: string | null = null;

const tokenListeners = new Set<TokenListener>();
const endListeners = new Set<EndListener>();

export function getAccessToken(): string | null {
    return accessToken;
}

export function getRefreshToken(): string | null {
    try {
        return sessionStorage.getItem(REFRESH_KEY);
    } catch {
        return null;
    }
}

export function setTokens(access: string, refresh: string): void {
    accessToken = access;
    try {
        sessionStorage.setItem(REFRESH_KEY, refresh);
    } catch {
    }
    tokenListeners.forEach((listener) => listener(access));
}

export function clearTokens(): void {
    accessToken = null;
    try {
        sessionStorage.removeItem(REFRESH_KEY);
    } catch {
    }
    tokenListeners.forEach((listener) => listener(null));
}

export function endSession(reason: SessionEndReason): void {
    clearTokens();
    endListeners.forEach((listener) => listener(reason));
}

export function onTokensChanged(listener: TokenListener): () => void {
    tokenListeners.add(listener);
    return () => {
        tokenListeners.delete(listener);
    };
}

export function onSessionEnded(listener: EndListener): () => void {
    endListeners.add(listener);
    return () => {
        endListeners.delete(listener);
    };
}
