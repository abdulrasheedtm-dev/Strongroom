import { Link } from 'react-router-dom';
import { listAccounts, listLedger } from '../../api/customer';
import { useAppSelector } from '../../app/hooks';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { Label } from '../../components/Label';
import { Money } from '../../components/Money';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { Panel } from '../../components/Panel';
import { useAsync } from '../../hooks/useAsync';
import { formatDateTime, greeting } from '../../lib/dates';
import { formatAmount, sumMoney } from '../../lib/money';
import { EventStream } from '../live/EventStream';
import { LedgerTable } from '../ledger/LedgerTable';
import { AccountsTable } from './AccountsTable';
import { useOpenAccount } from './useOpenAccount';

export function OverviewPage() {
  const user = useAppSelector((state) => state.auth.user);
  const tick = useAppSelector((state) => state.live.tick);
  const unread = useAppSelector((state) => state.live.unread);
  const accounts = useAsync(() => listAccounts(0, 100), [tick]);
  const ledger = useAsync(() => listLedger(0, 5), [tick]);
  const opener = useOpenAccount(() => accounts.reload());

  const rows = accounts.data?.content ?? [];
  const total = sumMoney(rows.map((account) => account.balance));
  const activeCount = rows.filter((account) => account.status === 'ACTIVE').length;
  const latest = ledger.data?.content[0];
  const name = user?.email.split('@')[0] ?? 'there';

  return (
    <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_320px]">
      <div className="min-w-0 space-y-6">
        <header className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <Label>Overview</Label>
            <h1 className="mt-1.5 text-2xl font-medium">
              {greeting()}, {name}
            </h1>
          </div>
          <Link to="/app/transfer">
            <span className="inline-flex min-h-11 items-center bg-ink px-5 text-[13px] font-medium uppercase tracking-[0.1em] text-surface hover:bg-accent">
              New transfer
            </span>
          </Link>
        </header>

        {accounts.error && !accounts.data ? <ErrorState error={accounts.error} onRetry={accounts.reload} /> : null}

        <section className="border border-line bg-surface p-6">
          <Label>Total balance &middot; INR</Label>
          <div className="mt-2 text-[40px] font-medium leading-none tabular-nums">
            {accounts.data ? formatAmount(total) : '\u2014'}
          </div>
          <div className="mt-6 grid gap-5 border-t border-line pt-5 sm:grid-cols-3">
            <div>
              <Label>Active accounts</Label>
              <div className="mt-1.5 text-base">{accounts.data ? `${activeCount} of ${rows.length}` : '\u2014'}</div>
            </div>
            <div>
              <Label>Latest entry</Label>
              <div className="mt-1.5 text-base">
                {latest ? (
                  <>
                    <Money value={latest.amount} signed tone={latest.entryType === 'CREDIT' ? 'credit' : 'debit'} />
                    <div className="mt-0.5 text-xs text-muted">{formatDateTime(latest.createdAt)}</div>
                  </>
                ) : (
                  '\u2014'
                )}
              </div>
            </div>
            <div>
              <Label>Unread notifications</Label>
              <div className="mt-1.5 text-base">
                <Link to="/app/notifications" className="underline underline-offset-2 hover:text-accent">
                  {unread}
                </Link>
              </div>
            </div>
          </div>
        </section>

        {opener.error ? <Alert tone="error">{opener.error}</Alert> : null}

        <Panel
          title="Accounts"
          flush
          action={
            <Button variant="secondary" size="sm" loading={opener.opening} onClick={opener.open}>
              Open account
            </Button>
          }
        >
          {accounts.loading && !accounts.data ? (
            <SkeletonRows />
          ) : rows.length === 0 ? (
            <div className="p-5">
              <EmptyState title="No accounts yet">Open your first account, then ask an administrator to fund it with a deposit.</EmptyState>
            </div>
          ) : (
            <AccountsTable accounts={rows} />
          )}
        </Panel>

        <Panel
          title="Latest ledger entries"
          flush
          action={
            <Link to="/app/ledger" className="text-[11px] uppercase tracking-[0.12em] text-muted hover:text-ink">
              View all
            </Link>
          }
        >
          {ledger.loading && !ledger.data ? (
            <SkeletonRows />
          ) : ledger.error && !ledger.data ? (
            <div className="p-5">
              <ErrorState error={ledger.error} onRetry={ledger.reload} />
            </div>
          ) : (ledger.data?.content.length ?? 0) === 0 ? (
            <div className="p-5">
              <EmptyState title="No entries yet">Deposits and transfers appear here as soon as they post.</EmptyState>
            </div>
          ) : (
            <LedgerTable rows={ledger.data?.content ?? []} />
          )}
        </Panel>
      </div>

      <EventStream />
    </div>
  );
}
