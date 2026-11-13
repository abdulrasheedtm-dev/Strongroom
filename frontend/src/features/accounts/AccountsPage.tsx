import { listAccounts } from '../../api/customer';
import { useAppSelector } from '../../app/hooks';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { PageHeader, Panel } from '../../components/Panel';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { AccountsTable } from './AccountsTable';
import { useOpenAccount } from './useOpenAccount';

export function AccountsPage() {
  const tick = useAppSelector((state) => state.live.tick);
  const accounts = useAsync(() => listAccounts(0, 100), [tick]);
  const opener = useOpenAccount(() => accounts.reload());
  const rows = accounts.data?.content ?? [];

  return (
    <>
      <PageHeader
        eyebrow="Accounts"
        title="Your accounts"
        action={
          <Button loading={opener.opening} onClick={opener.open}>
            Open account
          </Button>
        }
      />
      {opener.error ? (
        <div className="mb-5">
          <Alert tone="error">{opener.error}</Alert>
        </div>
      ) : null}
      {accounts.error && !accounts.data ? <ErrorState error={accounts.error} onRetry={accounts.reload} /> : null}
      <Panel flush>
        {accounts.loading && !accounts.data ? (
          <SkeletonRows rows={4} />
        ) : rows.length === 0 && !accounts.error ? (
          <div className="p-5">
            <EmptyState title="No accounts yet">
              Open an account to get an account number. An administrator can then fund it with a deposit.
            </EmptyState>
          </div>
        ) : (
          <AccountsTable accounts={rows} withActions />
        )}
      </Panel>
      <p className="mt-4 text-xs leading-relaxed text-muted">
        Blocked and closed accounts cannot send or receive money. Only an administrator can change an account&rsquo;s status.
      </p>
    </>
  );
}
