import {useEffect, useState} from 'react';
import {decodeJwt} from '../../lib/jwt';
import {getAccessToken, onTokensChanged} from '../../session/tokens';

function expiryOf(token: string | null): number | null {
    const claims = token ? decodeJwt(token) : null;
    return claims ? claims.exp * 1000 : null;
}

export function SessionInfo() {
    const [expiresAt, setExpiresAt] = useState<number | null>(() => expiryOf(getAccessToken()));

    useEffect(() => onTokensChanged((token) => setExpiresAt(expiryOf(token))), []);

    if (!expiresAt) return null;
    return (
        <p className="text-sm text-muted">
            Access token valid until{' '}
            <span className="font-mono tabular-nums text-ink">{new Date(expiresAt).toLocaleTimeString('en-GB')}</span>.
            It refreshes
            itself shortly before then.
        </p>
    );
}
