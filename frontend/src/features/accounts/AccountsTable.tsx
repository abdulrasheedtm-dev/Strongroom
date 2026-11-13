import { Link } from 'react-router-dom';
import type { Account } from '../../api/types';
import { AccountStatusChip } from '../../components/Chip';
import { Money } from '../../components/Money';
import { formatDateTime } from '../../lib/dates';
import { CopyButton } from './CopyButton';

export function AccountsTable({ accounts, withActions = false }: { accounts: Account[]; withActions?: boolean }) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[640px] border-collapse text-left">
        <thead>
          <tr className="text-[11px] uppercase tracking-[0.16em] text-muted">
            <th className="px-5 py-3 font-normal">Account</th>
            <th className="px-5 py-3 font-normal">Status</th>
            <th className="px-5 py-3 font-normal">Opened</th>
            <th className="px-5 py-3 text-right font-normal">Balance (INR)</th>
            {withActions ? <th className="px-5 py-3 font-normal">
              <span className="sr-only">Actions</span>
            </th> : null}
          </tr>
        </thead>
        <tbody>
          {accounts.map((account) => (
            <tr key={account.id} className="border-t border-line-soft">
              <td className="px-5 py-3.5">
                <span className="mr-3">{account.accountNumber}</span>
                {withActions ? <CopyButton value={account.accountNumber} /> : null}
              </td>
              <td className="px-5 py-3.5">
                <AccountStatusChip status={account.status} />
              </td>
              <td className="whitespace-nowrap px-5 py-3.5 text-muted">{formatDateTime(account.createdAt)}</td>
              <td className="px-5 py-3.5 text-right">
                <Money value={account.balance} />
              </td>
              {withActions ? (
                <td className="whitespace-nowrap px-5 py-3.5 text-right text-xs">
                  <Link className="mr-4 underline underline-offset-2 hover:text-accent" to={`/app/ledger?account=${encodeURIComponent(account.accountNumber)}`}>
                    Ledger
                  </Link>
                  {account.status === 'ACTIVE' ? (
                    <Link className="underline underline-offset-2 hover:text-accent" to={`/app/transfer?from=${encodeURIComponent(account.accountNumber)}`}>
                      Send
                    </Link>
                  ) : null}
                </td>
              ) : null}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
