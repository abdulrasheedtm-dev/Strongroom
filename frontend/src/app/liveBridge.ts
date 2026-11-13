import {liveReceived, liveReset, socketStatusChanged} from '../features/live/liveSlice';
import {startSocket, stopSocket} from '../features/live/socket';
import type {store as appStore} from './store';

type BridgeStore = Pick<typeof appStore, 'dispatch' | 'getState' | 'subscribe'>;

export function startLiveBridge(store: BridgeStore): void {
    let running = false;

    const sync = () => {
        const shouldRun = store.getState().auth.user?.role === 'CUSTOMER';
        if (shouldRun && !running) {
            running = true;
            startSocket({
                onStatus: (status) => {
                    store.dispatch(socketStatusChanged(status));
                },
                onMessage: (notification) => {
                    store.dispatch(liveReceived(notification));
                },
            });
        } else if (!shouldRun && running) {
            running = false;
            stopSocket();
            store.dispatch(liveReset());
        }
    };

    store.subscribe(sync);
    sync();
}
