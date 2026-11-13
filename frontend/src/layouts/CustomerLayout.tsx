import {useEffect} from 'react';
import {listNotifications} from '../api/customer';
import {useAppDispatch, useAppSelector} from '../app/hooks';
import {eventsSeeded, toStreamEvent, unreadSet} from '../features/live/liveSlice';
import {AppShell} from './AppShell';
import type {NavItem} from './AppShell';

export function CustomerLayout() {
    const dispatch = useAppDispatch();
    const unread = useAppSelector((state) => state.live.unread);

    useEffect(() => {
        let cancelled = false;
        listNotifications(0, 50)
            .then((page) => {
                if (cancelled) return;
                dispatch(unreadSet(page.content.filter((item) => !item.isRead).length));
                dispatch(eventsSeeded(page.content.map(toStreamEvent)));
            })
            .catch(() => undefined);
        return () => {
            cancelled = true;
        };
    }, [dispatch]);

    const items: NavItem[] = [
        {to: '/app', label: 'Overview', end: true},
        {to: '/app/accounts', label: 'Accounts'},
        {to: '/app/transfer', label: 'Transfers'},
        {to: '/app/ledger', label: 'Ledger'},
        {to: '/app/notifications', label: 'Notifications', badge: unread},
    ];
    return <AppShell items={items} areaLabel="Customer"/>;
}
