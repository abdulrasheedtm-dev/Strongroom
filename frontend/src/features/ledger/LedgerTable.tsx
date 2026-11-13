import type {LedgerRow} from '../../api/types';
import {Money} from '../../components/Money';
import {formatDateTime} from '../../lib/dates';
import {describeEntry} from '../../lib/ledger';

export function LedgerTable({rows}: { rows: LedgerRow[] }) {
    return (
        <div className="overflow-x-auto">
            <table className="w-full min-w-[640px] border-collapse text-left">
                <thead>
                <tr className="text-[11px] uppercase tracking-[0.16em] text-muted">
                    <th className="px-5 py-3 font-normal">Time</th>
                    <th className="px-5 py-3 font-normal">Entry</th>
                    <th className="px-5 py-3 font-normal">Account</th>
                    <th className="px-5 py-3 font-normal">Counterparty</th>
                    <th className="px-5 py-3 text-right font-normal">Amount (INR)</th>
                </tr>
                </thead>
                <tbody>
                {rows.map((row) => {
                    const entry = describeEntry(row);
                    return (
                        <tr key={row.ledgerId} className="border-t border-line-soft">
                            <td className="whitespace-nowrap px-5 py-3.5 text-muted">{formatDateTime(row.createdAt)}</td>
                            <td className="px-5 py-3.5 whitespace-nowrap">{entry.label}</td>
                            <td className="px-5 py-3.5">{row.accountNumber}</td>
                            <td className="px-5 py-3.5 text-muted">{entry.counterparty ?? '\u2014'}</td>
                            <td className="px-5 py-3.5 text-right">
                                <Money value={row.amount} signed
                                       tone={row.entryType === 'CREDIT' ? 'credit' : 'debit'}/>
                            </td>
                        </tr>
                    );
                })}
                </tbody>
            </table>
        </div>
    );
}
