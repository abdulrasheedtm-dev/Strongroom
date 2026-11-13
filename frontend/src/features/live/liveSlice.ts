import {createSlice} from '@reduxjs/toolkit';
import type {PayloadAction} from '@reduxjs/toolkit';
import type {AppNotification, LiveNotification, NotificationType} from '../../api/types';

export type SocketStatus = 'idle' | 'connecting' | 'live' | 'offline';

export interface StreamEvent {
    notificationId: number;
    referenceId: number;
    type: NotificationType;
    message: string;
    createdAt: string;
    live: boolean;
}

export interface Toast {
    id: number;
    title: string;
    body: string;
}

interface LiveState {
    socket: SocketStatus;
    events: StreamEvent[];
    unread: number;
    tick: number;
    toasts: Toast[];
    nextToastId: number;
}

const MAX_EVENTS = 30;

const initialState: LiveState = {socket: 'idle', events: [], unread: 0, tick: 0, toasts: [], nextToastId: 1};

const TITLES: Record<NotificationType, string> = {
    TRANSFER_SENT: 'Transfer sent',
    TRANSFER_RECEIVED: 'Transfer received',
    DEPOSIT_COMPLETED: 'Deposit credited',
};

export function notificationTitle(type: NotificationType): string {
    return TITLES[type];
}

function merge(existing: StreamEvent[], incoming: StreamEvent[]): StreamEvent[] {
    const byId = new Map<number, StreamEvent>();
    for (const event of existing) byId.set(event.notificationId, event);
    for (const event of incoming) {
        const current = byId.get(event.notificationId);
        byId.set(event.notificationId, current ? {...event, live: current.live || event.live} : event);
    }
    return Array.from(byId.values())
        .sort((a, b) => b.notificationId - a.notificationId)
        .slice(0, MAX_EVENTS);
}

export function toStreamEvent(notification: AppNotification): StreamEvent {
    return {
        notificationId: notification.notificationId,
        referenceId: notification.referenceId,
        type: notification.type,
        message: notification.message,
        createdAt: notification.createdAt,
        live: false,
    };
}

const liveSlice = createSlice({
    name: 'live',
    initialState,
    reducers: {
        socketStatusChanged(state, action: PayloadAction<SocketStatus>) {
            state.socket = action.payload;
        },
        eventsSeeded(state, action: PayloadAction<StreamEvent[]>) {
            state.events = merge(state.events, action.payload);
        },
        liveReceived(state, action: PayloadAction<LiveNotification>) {
            const incoming = action.payload;
            const alreadySeen = state.events.some((event) => event.notificationId === incoming.notificationId);
            state.events = merge(state.events, [
                {
                    notificationId: incoming.notificationId,
                    referenceId: incoming.referenceId,
                    type: incoming.type,
                    message: incoming.message,
                    createdAt: incoming.createdAt,
                    live: true,
                },
            ]);
            state.tick += 1;
            if (!alreadySeen) {
                state.unread += 1;
                state.toasts.push({id: state.nextToastId, title: TITLES[incoming.type], body: incoming.message});
                state.nextToastId += 1;
            }
        },
        unreadSet(state, action: PayloadAction<number>) {
            state.unread = Math.max(0, action.payload);
        },
        unreadDecremented(state) {
            state.unread = Math.max(0, state.unread - 1);
        },
        toastPushed(state, action: PayloadAction<{ title: string; body: string }>) {
            state.toasts.push({id: state.nextToastId, ...action.payload});
            state.nextToastId += 1;
        },
        toastDismissed(state, action: PayloadAction<number>) {
            state.toasts = state.toasts.filter((toast) => toast.id !== action.payload);
        },
        liveReset() {
            return initialState;
        },
    },
});

export const {
    socketStatusChanged,
    eventsSeeded,
    liveReceived,
    unreadSet,
    unreadDecremented,
    toastPushed,
    toastDismissed,
    liveReset,
} = liveSlice.actions;
export default liveSlice.reducer;
