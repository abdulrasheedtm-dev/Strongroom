import { useState } from 'react';
import { listNotifications, markNotificationRead } from '../../api/customer';
import { useAppDispatch, useAppSelector } from '../../app/hooks';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { Pagination } from '../../components/Pagination';
import { PageHeader, Panel } from '../../components/Panel';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { formatDateTime } from '../../lib/dates';
import { describeError } from '../../lib/errors';
import { unreadDecremented } from '../live/liveSlice';

export function NotificationsPage() {
  const dispatch = useAppDispatch();
  const tick = useAppSelector((state) => state.live.tick);
  const [page, setPage] = useState(0);
  const [readIds, setReadIds] = useState<ReadonlySet<number>>(new Set());
  const [busyId, setBusyId] = useState<number | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const list = useAsync(() => listNotifications(page, 20), [page, tick]);
  const items = list.data?.content ?? [];

  async function markRead(notificationId: number) {
    setBusyId(notificationId);
    setActionError(null);
    try {
      await markNotificationRead(notificationId);
      setReadIds((previous) => new Set(previous).add(notificationId));
      dispatch(unreadDecremented());
    } catch (error) {
      setActionError(describeError(error));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Notifications" title="What has happened" />
      {actionError ? (
        <div className="mb-5">
          <Alert tone="error">{actionError}</Alert>
        </div>
      ) : null}
      {list.error && !list.data ? <ErrorState error={list.error} onRetry={list.reload} /> : null}
      <Panel flush>
        {list.loading && !list.data ? (
          <SkeletonRows rows={5} />
        ) : items.length === 0 && !list.error ? (
          <div className="p-5">
            <EmptyState title="Nothing yet">You will see a notification each time money moves on one of your accounts.</EmptyState>
          </div>
        ) : (
          <>
            <ul>
              {items.map((item) => {
                const unread = !item.isRead && !readIds.has(item.notificationId);
                return (
                  <li key={item.notificationId} className="flex flex-wrap items-start justify-between gap-3 border-t border-line-soft px-5 py-4 first:border-t-0">
                    <div className="flex min-w-0 gap-3">
                      <span aria-hidden="true" className={`mt-0.5 ${unread ? 'text-accent' : 'text-line'}`}>
                        &#9679;
                      </span>
                      <div className="min-w-0">
                        <div className="text-[11px] uppercase tracking-[0.12em] text-muted">
                          #{item.notificationId} &middot; {item.type}
                          {unread ? <span className="sr-only"> (unread)</span> : null}
                        </div>
                        <div className="mt-1 leading-relaxed">{item.message}</div>
                        <div className="mt-1 text-xs text-muted">{formatDateTime(item.createdAt)}</div>
                      </div>
                    </div>
                    {unread ? (
                      <Button variant="secondary" size="sm" loading={busyId === item.notificationId} onClick={() => markRead(item.notificationId)}>
                        Mark read
                      </Button>
                    ) : null}
                  </li>
                );
              })}
            </ul>
            <Pagination page={page} totalPages={list.data?.totalPages ?? 0} onChange={setPage} />
          </>
        )}
      </Panel>
    </>
  );
}
