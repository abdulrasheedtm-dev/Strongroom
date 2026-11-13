import {useEffect, useState} from 'react';
import {ping} from '../../api/health';

export type ApiStatus = 'checking' | 'online' | 'offline';

export function useApiStatus(): ApiStatus {
    const [status, setStatus] = useState<ApiStatus>('checking');

    useEffect(() => {
        let cancelled = false;
        const check = () => {
            ping()
                .then(() => {
                    if (!cancelled) setStatus('online');
                })
                .catch(() => {
                    if (!cancelled) setStatus('offline');
                });
        };
        check();
        const id = window.setInterval(check, 20_000);
        return () => {
            cancelled = true;
            window.clearInterval(id);
        };
    }, []);

    return status;
}
