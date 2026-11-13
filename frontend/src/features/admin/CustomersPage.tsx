import { useState } from 'react';
import { Link } from 'react-router-dom';
import { listCustomers, setCustomerEnabled } from '../../api/admin';
import type { AdminCustomer } from '../../api/types';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { Chip } from '../../components/Chip';
import { TextField } from '../../components/Input';
import { Pagination } from '../../components/Pagination';
import { PageHeader, Panel } from '../../components/Panel';
import { EmptyState, ErrorState, SkeletonRows } from '../../components/States';
import { useAsync } from '../../hooks/useAsync';
import { describeError } from '../../lib/errors';

export function CustomersPage() {
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [confirmId, setConfirmId] = useState<number | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const customers = useAsync(() => listCustomers(page, 20), [page]);

  const needle = search.trim().toLowerCase();
  const rows = (customers.data?.content ?? []).filter((customer) => customer.email.toLowerCase().includes(needle));

  async function toggle(customer: AdminCustomer) {
    setBusyId(customer.id);
    setActionError(null);
    try {
      await setCustomerEnabled(customer.id, !customer.isEnabled);
      setConfirmId(null);
      customers.reload();
    } catch (error) {
      setActionError(describeError(error));
    } finally {
      setBusyId(null);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Customers" title="Customer profiles" />
      <div className="mb-5 max-w-sm">
        <TextField label="Filter this page by email" value={search} onChange={(event) => setSearch(event.target.value)} autoComplete="off" />
      </div>
      {actionError ? (
        <div className="mb-5">
          <Alert tone="error">{actionError}</Alert>
        </div>
      ) : null}
      {customers.error && !customers.data ? <ErrorState error={customers.error} onRetry={customers.reload} /> : null}
      <Panel flush>
        {customers.loading && !customers.data ? (
          <SkeletonRows rows={5} />
        ) : rows.length === 0 && !customers.error ? (
          <div className="p-5">
            <EmptyState title={needle ? 'No customers match this filter' : 'No customers yet'}>
              {needle ? 'The filter only searches the page you are on.' : 'Customers appear here after they register.'}
            </EmptyState>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full min-w-[640px] border-collapse text-left">
                <thead>
                  <tr className="text-[11px] uppercase tracking-[0.16em] text-muted">
                    <th className="px-5 py-3 font-normal">ID</th>
                    <th className="px-5 py-3 font-normal">Email</th>
                    <th className="px-5 py-3 font-normal">Status</th>
                    <th className="px-5 py-3 font-normal">
                      <span className="sr-only">Actions</span>
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {rows.map((customer) => (
                    <tr key={customer.id} className="border-t border-line-soft">
                      <td className="px-5 py-3.5 text-muted">#{customer.id}</td>
                      <td className="px-5 py-3.5">{customer.email}</td>
                      <td className="px-5 py-3.5">
                        <Chip tone={customer.isEnabled ? 'accent' : 'warn'}>{customer.isEnabled ? 'Enabled' : 'Disabled'}</Chip>
                      </td>
                      <td className="px-5 py-3.5 text-right">
                        <div className="flex flex-wrap items-center justify-end gap-3">
                          <Link
                            to={`/admin/customers/${customer.id}`}
                            className="text-xs underline underline-offset-2 hover:text-accent"
                          >
                            Open
                          </Link>
                          {confirmId === customer.id ? (
                            <>
                              <Button
                                size="sm"
                                variant={customer.isEnabled ? 'danger' : 'primary'}
                                loading={busyId === customer.id}
                                onClick={() => toggle(customer)}
                              >
                                Confirm {customer.isEnabled ? 'disable' : 'enable'}
                              </Button>
                              <Button size="sm" variant="ghost" disabled={busyId === customer.id} onClick={() => setConfirmId(null)}>
                                Cancel
                              </Button>
                            </>
                          ) : (
                            <Button size="sm" variant="secondary" onClick={() => setConfirmId(customer.id)}>
                              {customer.isEnabled ? 'Disable' : 'Enable'}
                            </Button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination page={page} totalPages={customers.data?.totalPages ?? 0} onChange={setPage} />
          </>
        )}
      </Panel>
      <p className="mt-4 text-xs leading-relaxed text-muted">
        A disabled customer cannot sign in or move money. Existing sessions stop working at the next token refresh.
      </p>
    </>
  );
}
