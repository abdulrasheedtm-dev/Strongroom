import {useAppSelector} from '../../app/hooks';
import {DarkPanel} from '../../components/Panel';
import {formatEventStamp} from '../../lib/dates';
import type {SocketStatus} from './liveSlice';

const STATUS: Record<SocketStatus, { text: string; tone: string }> = {
    idle: {text: '\u25CB IDLE', tone: 'text-panel-muted'},
    connecting: {text: '\u25CB CONNECTING', tone: 'text-panel-muted'},
    live: {text: '\u25CF LIVE', tone: 'text-accent-light'},
    offline: {text: '\u25CB RECONNECTING', tone: 'text-danger-light'},
};

function EventTime({value}: { value: string }) {
    const stamp = formatEventStamp(value);
    if (!stamp) return <div className="text-panel-muted">{'\u2014'}</div>;
    return (
        <div className="flex flex-wrap items-center gap-x-2 text-panel-muted">
      <span>
        {stamp.date} &middot; {stamp.time}
      </span>
            {stamp.relative ? (
                <span
                    className="border border-panel-line px-1.5 text-[10px] uppercase tracking-[0.12em] text-accent-light">{stamp.relative}</span>
            ) : null}
        </div>
    );
}

export function EventStream({limit = 6}: { limit?: number }) {
    const events = useAppSelector((state) => state.live.events);
    const socket = useAppSelector((state) => state.live.socket);
    const status = STATUS[socket];
    const shown = events.slice(0, limit);

    return (
        <DarkPanel
            title="Event stream"
            status={<span className={status.tone}>{status.text}</span>}
            subtitle="source: strongroom.financial.transaction.completed"
        >
            {shown.length === 0 ? (
                <p className="border-t border-panel-line pt-4 text-xs leading-relaxed text-panel-muted">
                    Nothing yet. Money movements show up here the moment they post.
                </p>
            ) : (
                <ol aria-live="polite">
                    {shown.map((event) => (
                        <li key={event.notificationId}
                            className="border-t border-panel-line py-3 text-xs leading-relaxed first:border-t first:pt-3">
                            <span className="text-accent-light">#{event.notificationId}</span>
                            {event.live ? <span
                                className="ml-2 text-[10px] uppercase tracking-[0.12em] text-panel-ink">new</span> : null}
                            <div className="mt-0.5 text-panel-ink">{event.type}</div>
                            <div className="text-panel-muted">{event.message}</div>
                            <EventTime value={event.createdAt}/>
                        </li>
                    ))}
                </ol>
            )}
        </DarkPanel>
    );
}
