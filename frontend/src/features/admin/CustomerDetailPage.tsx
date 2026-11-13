import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { findCustomer, listCustomerAccounts, setAccountStatus, setCustomerEnabled } from '../../api/admin';
import type { Account, AccountStatus } from '../../api/types';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { AccountStatusChip, Chip } from '../../components/Chip';
import { Money } from '../../components/Money';
import { PageHeader, Panel } from '../../components/Panel';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { formatDateTime } from '../../lib/dates';
import { describeError } from '../../lib/errors';
import { DepositForm } from './DepositForm';

export function CustomerDetailPage() {
  const { userId } = useParams();
  const id = Number(userId);
  const valid = Number.isInteger(id) && id > 0;

  const customer = useAsync(() => (valid ? findCustomer(id) : Promise.resolve(null)), [id]);
  const accounts = useAsync(() => (valid ? listCustomerAccounts(id, 0, 100) : Promise.reject(new Error('invalid'))), [id]);

  const [confirmingClose, setConfirmingClose] = useState<number | null>(null);
  const [confirmingToggle, setConfirmingToggle] = useState(false);
  const [busy, setBusy] = useState<string | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);

  async function changeStatus(account: Account, status: AccountStatus) {
    setBusy(`account-${account.id}`);
    setActionError(null);
    try {
      await setAccountStatus(account.id, status);
      setConfirmingClose(null);
      accounts.reload();
    } catch (error) {
      setActionError(describeError(error));
    } finally {
      setBusy(null);
    }
  }

  async function toggleCustomer(enabled: boolean) {
    setBusy('customer');
    setActionError(null);
    try {
      await setCustomerEnabled(id, enabled);
      setConfirmingToggle(false);
      customer.reload();
    } catch (error) {
      setActionError(describeError(error));
    } finally {
      setBusy(null);
    }
  }

  if (!valid) {
    return <EmptyState title="That is not a valid customer">Go back to the customer list and open a customer from there.</EmptyState>;
  }

  const found = customer.data;
  const rows = accounts.data?.content ?? [];

  return (
    <>
      <PageHeader
        eyebrow="Customer"
        title={found ? found.email : `Customer #${id}`}
        action={
          <Link to="/admin" className="text-[11px] uppercase tracking-[0.12em] text-muted hover:text-ink">
            &larr; All customers
          </Link>
        }
      />

      {actionError ? (
        <div className="mb-5">
          <Alert tone="error">{actionError}</Alert>
        </div>
      ) : null}

      {customer.error && !customer.data ? <ErrorState error={customer.error} onRetry={customer.reload} /> : null}
      {!customer.loading && !found && !customer.error ? (
        <div className="mb-5">
          <Alert tone="warning">We could not find this customer in the list. Their accounts are shown if they exist.</Alert>
        </div>
      ) : null}

      <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_360px]">
        <div className="min-w-0 space-y-6">
          {found ? (
            <Panel title="Profile">
              <div className="flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="text-muted">#{found.id}</div>
                  <div className="mt-1">{found.email}</div>
                </div>
                <div className="flex flex-wrap items-center gap-3">
                  <Chip tone={found.isEnabled ? 'accent' : 'warn'}>{found.isEnabled ? 'Enabled' : 'Disabled'}</Chip>
                  {confirmingToggle ? (
                    <>
                      <Button
                        size="sm"
                        variant={found.isEnabled ? 'danger' : 'primary'}
                        loading={busy === 'customer'}
                        onClick={() => toggleCustomer(!found.isEnabled)}
                      >
                        Confirm {found.isEnabled ? 'disable' : 'enable'}
                      </Button>
                      <Button size="sm" variant="ghost" disabled={busy === 'customer'} onClick={() => setConfirmingToggle(false)}>
                        Cancel
                      </Button>
                    </>
                  ) : (
                    <Button size="sm" variant="secondary" onClick={() => setConfirmingToggle(true)}>
                      {found.isEnabled ? 'Disable' : 'Enable'}
                    </Button>
                  )}
                </div>
              </div>
            </Panel>
          ) : null}

          <Panel title="Accounts" flush>
            {accounts.error && !accounts.data ? (
              <div className="p-5">
                <ErrorState error={accounts.error} onRetry={accounts.reload} />
              </div>
            ) : accounts.loading && !accounts.data ? (
              <SkeletonRows />
            ) : rows.length === 0 ? (
              <div className="p-5">
                <EmptyState title="No accounts">This customer has not opened an account yet.</EmptyState>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full min-w-[680px] border-collapse text-left">
                  <thead>
                    <tr className="text-[11px] uppercase tracking-[0.16em] text-muted">
                      <th className="px-5 py-3 font-normal">Account</th>
                      <th className="px-5 py-3 font-normal">Status</th>
                      <th className="px-5 py-3 font-normal">Opened</th>
                      <th className="px-5 py-3 text-right font-normal">Balance (INR)</th>
                      <th className="px-5 py-3 font-normal">
                        <span className="sr-only">Actions</span>
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {rows.map((account) => {
                      const working = busy === `account-${account.id}`;
                      return (
                        <tr key={account.id} className="border-t border-line-soft">
                          <td className="px-5 py-3.5">
                            {account.accountNumber}
                            <div className="text-xs text-muted">ID {account.id}</div>
                          </td>
                          <td className="px-5 py-3.5">
                            <AccountStatusChip status={account.status} />
                          </td>
                          <td className="whitespace-nowrap px-5 py-3.5 text-muted">{formatDateTime(account.createdAt)}</td>
                          <td className="px-5 py-3.5 text-right">
                            <Money value={account.balance} />
                          </td>
                          <td className="px-5 py-3.5">
                            <div className="flex flex-wrap items-center justify-end gap-2">
                              {account.status === 'ACTIVE' ? (
                                <Button size="sm" variant="secondary" loading={working} onClick={() => changeStatus(account, 'BLOCKED')}>
                                  Block
                                </Button>
                              ) : null}
                              {account.status === 'BLOCKED' ? (
                                <Button size="sm" variant="secondary" loading={working} onClick={() => changeStatus(account, 'ACTIVE')}>
                                  Activate
                                </Button>
                              ) : null}
                              {account.status !== 'CLOSED' ? (
                                confirmingClose === account.id ? (
                                  <>
                                    <Button size="sm" variant="danger" loading={working} onClick={() => changeStatus(account, 'CLOSED')}>
                                      Confirm close
                                    </Button>
                                    <Button size="sm" variant="ghost" disabled={working} onClick={() => setConfirmingClose(null)}>
                                      Cancel
                                    </Button>
                                  </>
                                ) : (
                                  <Button size="sm" variant="ghost" onClick={() => setConfirmingClose(account.id)}>
                                    Close
                                  </Button>
                                )
                              ) : (
                                <span className="text-xs text-muted">Closed for good</span>
                              )}
                            </div>
                            {confirmingClose === account.id ? (
                              <p className="mt-2 text-right text-xs text-danger">A closed account can never be reopened.</p>
                            ) : null}
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </Panel>
        </div>

        <DepositForm accounts={rows} onDeposited={accounts.reload} />
      </div>
    </>
  );
}
