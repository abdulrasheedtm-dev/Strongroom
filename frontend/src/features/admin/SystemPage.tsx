import { useEffect, useState } from 'react';
import { eventStats } from '../../api/admin';
import { Alert } from '../../components/Alert';
import { Label } from '../../components/Label';
import { PageHeader, Panel } from '../../components/Panel';
import { ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { useApiStatus } from '../live/useApiStatus';

const REFRESH_MS = 5000;

export function SystemPage() {
  const [tick, setTick] = useState(0);
  const apiStatus = useApiStatus();
  const stats = useAsync(eventStats, [tick]);

  useEffect(() => {
    const id = window.setInterval(() => setTick((value) => value + 1), REFRESH_MS);
    return () => window.clearInterval(id);
  }, []);

  const published = stats.data?.published ?? 0;
  const pending = stats.data?.unpublished ?? 0;

  return (
    <>
      <PageHeader eyebrow="System" title="Outbox and API status" />
      {stats.error && !stats.data ? <ErrorState error={stats.error} onRetry={stats.reload} /> : null}

      <Panel title="Event outbox" flush>
        {stats.loading && !stats.data ? (
          <SkeletonRows rows={2} />
        ) : (
          <div className="grid gap-6 p-5 sm:grid-cols-3">
            <div>
              <Label>Published</Label>
              <div className="mt-1.5 text-[32px] font-medium tabular-nums">{published}</div>
            </div>
            <div>
              <Label>Pending</Label>
              <div className={`mt-1.5 text-[32px] font-medium tabular-nums ${pending > 0 ? 'text-warn' : ''}`}>{pending}</div>
            </div>
            <div>
              <Label>Total events</Label>
              <div className="mt-1.5 text-[32px] font-medium tabular-nums">{published + pending}</div>
            </div>
          </div>
        )}
      </Panel>

      {pending > 0 ? (
        <div className="mt-5">
          <Alert tone="warning">
            {pending} event{pending === 1 ? ' is' : 's are'} waiting to be published. A few seconds is normal after a transfer. If this
            number stays above zero, the publisher cannot reach Kafka; events stay safe in the database and publish when Kafka returns.
          </Alert>
        </div>
      ) : null}

      <Panel title="API" className="mt-6">
        <div className="flex items-center justify-between gap-4">
          <span className="text-muted">Health endpoint</span>
          {apiStatus === 'online' ? (
            <span className="text-accent">&#9679; Online</span>
          ) : apiStatus === 'offline' ? (
            <span className="text-danger">&#9675; Offline</span>
          ) : (
            <span className="text-muted">&#9675; Checking</span>
          )}
        </div>
      </Panel>

      <p className="mt-5 max-w-2xl text-xs leading-relaxed text-muted">
        Every transfer and deposit writes an event row in the same database transaction as the money movement. A publisher sends
        pending rows to Kafka, and a consumer turns them into customer notifications. This page refreshes every five seconds.
      </p>
    </>
  );
}
