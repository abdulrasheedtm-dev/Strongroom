import {refreshSession} from '../api/http';
import {decodeJwt} from '../lib/jwt';
import {onTokensChanged} from './tokens';

const REFRESH_MARGIN_MS = 30_000;
const MIN_DELAY_MS = 5_000;

export function startRefreshScheduler(): () => void {
    let timer: number | undefined;

    const clear = () => {
        if (timer !== undefined) {
            window.clearTimeout(timer);
            timer = undefined;
        }
    };

    const unsubscribe = onTokensChanged((accessToken) => {
        clear();
        if (!accessToken) return;
        const claims = decodeJwt(accessToken);
        if (!claims) return;
        const delay = Math.max(claims.exp * 1000 - Date.now() - REFRESH_MARGIN_MS, MIN_DELAY_MS);
        timer = window.setTimeout(() => {
            refreshSession().catch(() => undefined);
        }, delay);
    });

    return () => {
        unsubscribe();
        clear();
    };
}
