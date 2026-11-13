import {Client} from '@stomp/stompjs';
import type {LiveNotification} from '../../api/types';
import {refreshSession} from '../../api/http';
import {decodeJwt} from '../../lib/jwt';
import {getAccessToken} from '../../session/tokens';
import type {SocketStatus} from './liveSlice';
import {parseLiveNotification} from './parse';

interface Handlers {
    onStatus: (status: SocketStatus) => void;
    onMessage: (notification: LiveNotification) => void;
}

const TOKEN_MARGIN_MS = 15_000;

let client: Client | null = null;

export function startSocket(handlers: Handlers): void {
    if (client) return;

    const brokerURL = import.meta.env.VITE_WS_URL ?? 'ws://localhost:8080/ws';
    const stomp = new Client({
        brokerURL,
        reconnectDelay: 5000,
        beforeConnect: async (active) => {
            const current = getAccessToken();
            const claims = current ? decodeJwt(current) : null;
            if (!claims || claims.exp * 1000 - Date.now() < TOKEN_MARGIN_MS) {
                await refreshSession().catch(() => undefined);
            }
            const token = getAccessToken();
            active.connectHeaders = token ? {Authorization: `Bearer ${token}`} : {};
        },
        onConnect: () => {
            handlers.onStatus('live');
            stomp.subscribe('/user/queue/notifications', (frame) => {
                const notification = parseLiveNotification(frame.body);
                if (notification) handlers.onMessage(notification);
            });
        },
        onWebSocketClose: () => handlers.onStatus('offline'),
        onStompError: () => handlers.onStatus('offline'),
    });

    client = stomp;
    handlers.onStatus('connecting');
    stomp.activate();
}

export function stopSocket(): void {
    if (!client) return;
    const active = client;
    client = null;
    void active.deactivate();
}
