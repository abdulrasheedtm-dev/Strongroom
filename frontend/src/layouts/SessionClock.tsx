import {useEffect, useState} from 'react';
import {formatCountdown} from '../lib/dates';
import {decodeJwt} from '../lib/jwt';
import {getAccessToken, onTokensChanged} from '../session/tokens';

function expiryOf(token: string | null): number | null {
    const claims = token ? decodeJwt(token) : null;
    return claims ? claims.exp * 1000 : null;
}

export function SessionClock() {
    const [expiresAt, setExpiresAt] = useState<number | null>(() => expiryOf(getAccessToken()));
    const [now, setNow] = useState(() => Date.now());

    useEffect(() => onTokensChanged((token) => setExpiresAt(expiryOf(token))), []);

    useEffect(() => {
        const id = window.setInterval(() => setNow(Date.now()), 1000);
        return () => window.clearInterval(id);
    }, []);

    if (!expiresAt) return null;
    return (
        <div>
            <div>TOKEN {formatCountdown((expiresAt - now) / 1000)}</div>
            <div>AUTO-RENEWS</div>
        </div>
    );
}
