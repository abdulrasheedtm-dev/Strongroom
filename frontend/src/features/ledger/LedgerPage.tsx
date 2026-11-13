import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { listAccounts, listLedger, listLedgerForAccount } from '../../api/customer';
import { useAppSelector } from '../../app/hooks';
import { SelectField } from '../../components/Input';
import { Pagination } from '../../components/Pagination';
import { PageHeader, Panel } from '../../components/Panel';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { LedgerTable } from './LedgerTable';

const PAGE_SIZE = 20;

export function LedgerPage() {
  const [params, setParams] = useSearchParams();
  const account = params.get('account') ?? '';
  const [page, setPage] = useState(0);
  const tick = useAppSelector((state) => state.live.tick);
  const accounts = useAsync(() => listAccounts(0, 100), []);
  const ledger = useAsync(
    () => (account ? listLedgerForAccount(account, page, PAGE_SIZE) : listLedger(page, PAGE_SIZE)),
    [account, page, tick],
  );

  const rows = ledger.data?.content ?? [];

  function changeAccount(next: string) {
    setPage(0);
    setParams(next ? { account: next } : {});
  }

  return (
    <>
      <PageHeader eyebrow="Ledger" title="Every entry on your accounts" />
      <div className="mb-5 max-w-sm">
        <SelectField label="Account" value={account} onChange={(event) => changeAccount(event.target.value)}>
          <option value="">All accounts</option>
          {(accounts.data?.content ?? []).map((item) => (
            <option key={item.id} value={item.accountNumber}>
              {item.accountNumber}
            </option>
          ))}
        </SelectField>
      </div>

      {ledger.error && !ledger.data ? <ErrorState error={ledger.error} onRetry={ledger.reload} /> : null}
      <Panel flush>
        {ledger.loading && !ledger.data ? (
          <SkeletonRows rows={5} />
        ) : rows.length === 0 && !ledger.error ? (
          <div className="p-5">
            <EmptyState title="No entries here yet">
              Each deposit writes one credit. Each transfer writes a debit on one account and a credit on the other.
            </EmptyState>
          </div>
        ) : (
          <>
            <LedgerTable rows={rows} />
            <Pagination page={page} totalPages={ledger.data?.totalPages ?? 0} onChange={setPage} />
          </>
        )}
      </Panel>
    </>
  );
}
