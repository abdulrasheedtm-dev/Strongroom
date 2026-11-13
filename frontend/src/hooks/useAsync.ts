import {useCallback, useEffect, useRef, useState} from 'react';

export interface AsyncState<T> {
    data: T | null;
    error: unknown;
    loading: boolean;
    reload: () => void;
}

export function useAsync<T>(fetcher: () => Promise<T>, deps: readonly unknown[]): AsyncState<T> {
    const [data, setData] = useState<T | null>(null);
    const [error, setError] = useState<unknown>(null);
    const [loading, setLoading] = useState(true);
    const [version, setVersion] = useState(0);
    const fetcherRef = useRef(fetcher);

    useEffect(() => {
        fetcherRef.current = fetcher;
    });

    useEffect(() => {
        let cancelled = false;
        setLoading(true);
        fetcherRef
            .current()
            .then((result) => {
                if (cancelled) return;
                setData(result);
                setError(null);
            })
            .catch((failure: unknown) => {
                if (!cancelled) setError(failure);
            })
            .finally(() => {
                if (!cancelled) setLoading(false);
            });
        return () => {
            cancelled = true;
        };
    }, [...deps, version]);

    const reload = useCallback(() => setVersion((value) => value + 1), []);

    return {data, error, loading, reload};
}
