import {useEffect, useRef, useState} from 'react';
import {useSearchParams} from 'react-router-dom';
import {ApiError} from '../../api/ApiError';
import {listAccounts, postTransfer} from '../../api/customer';
import type {TransferResult} from '../../api/types';
import {useAppSelector} from '../../app/hooks';
import {Alert} from '../../components/Alert';
import {Button} from '../../components/Button';
import {SelectField, TextField} from '../../components/Input';
import {Label} from '../../components/Label';
import {DarkPanel, PageHeader, Panel} from '../../components/Panel';
import {EmptyState, ErrorState, SkeletonRows} from '../../components/States';
import {useAsync} from '../../hooks/useAsync';
import {formatDateTime} from '../../lib/dates';
import {describeError} from '../../lib/errors';
import {formatAmount, parseAmountInput} from '../../lib/money';
import {newIdempotencyKey} from '../../lib/uuid';

type Phase = 'editing' | 'reviewing' | 'posting' | 'done' | 'failed';
type StepState = 'waiting' | 'active' | 'done' | 'failed';

interface FormErrors {
    from?: string;
    to?: string;
    amount?: string;
}

interface Step {
    name: string;
    state: StepState;
    detail: string;
}

const STATE_LABEL: Record<StepState, { text: string; tone: string }> = {
    waiting: {text: '\u2014', tone: 'text-panel-muted'},
    active: {text: '\u2026', tone: 'text-accent-light'},
    done: {text: 'OK', tone: 'text-accent-light'},
    failed: {text: 'FAILED', tone: 'text-danger-light'},
};

function Pipeline({steps}: { steps: Step[] }) {
    return (
        <DarkPanel title="Pipeline" subtitle="what happens to this transfer, step by step">
            <ol>
                {steps.map((step, index) => {
                    const label = STATE_LABEL[step.state];
                    return (
                        <li key={step.name}
                            className="flex items-start justify-between gap-3 border-t border-panel-line py-3 text-xs">
                            <div>
                                <div className="text-panel-ink">
                                    <span className="mr-2 text-panel-muted">{String(index + 1).padStart(2, '0')}</span>
                                    {step.name}
                                </div>
                                <div className="mt-0.5 pl-6 text-panel-muted">{step.detail}</div>
                            </div>
                            <span className={`shrink-0 ${label.tone}`}>{label.text}</span>
                        </li>
                    );
                })}
            </ol>
        </DarkPanel>
    );
}

function SummaryRow({label, value}: { label: string; value: string }) {
    return (
        <div className="flex items-baseline justify-between gap-4 border-t border-line-soft py-3 first:border-t-0">
            <Label>{label}</Label>
            <span className="break-all text-right">{value}</span>
        </div>
    );
}

export function TransferPage() {
    const [params] = useSearchParams();
    const tick = useAppSelector((state) => state.live.tick);
    const events = useAppSelector((state) => state.live.events);
    const accounts = useAsync(() => listAccounts(0, 100), [tick]);

    const [phase, setPhase] = useState<Phase>('editing');
    const [from, setFrom] = useState(params.get('from') ?? '');
    const [to, setTo] = useState('');
    const [amountText, setAmountText] = useState('');
    const [errors, setErrors] = useState<FormErrors>({});
    const [formError, setFormError] = useState<string | null>(null);
    const [result, setResult] = useState<TransferResult | null>(null);
    const [sentKey, setSentKey] = useState<string | null>(null);
    const [afterBalance, setAfterBalance] = useState<number | null | undefined>(undefined);
    const [notifyTimedOut, setNotifyTimedOut] = useState(false);
    const keyRef = useRef<{ key: string; signature: string } | null>(null);

    const allAccounts = accounts.data?.content ?? [];
    const activeAccounts = allAccounts.filter((account) => account.status === 'ACTIVE');
    const firstActive = activeAccounts[0]?.accountNumber ?? '';
    const source = allAccounts.find((account) => account.accountNumber === from);
    const target = to.trim().toUpperCase();

    useEffect(() => {
        if (!from && firstActive) setFrom(firstActive);
    }, [from, firstActive]);

    useEffect(() => {
        if (phase !== 'done') return;
        const timer = window.setTimeout(() => setNotifyTimedOut(true), 10_000);
        return () => window.clearTimeout(timer);
    }, [phase]);

    function validate(): { found: FormErrors; amount: number | null } {
        const found: FormErrors = {};
        if (!source || source.status !== 'ACTIVE') found.from = 'Choose an active account to send from.';
        if (!target) found.to = 'Enter the receiving account number.';
        else if (target === from) found.to = 'Choose a different account to send to.';
        const amount = parseAmountInput(amountText);
        if (amount === null) found.amount = 'Enter an amount above zero with at most two decimals.';
        else if (source && amount > source.balance) found.amount = 'This is more than the account balance.';
        return {found, amount};
    }

    function review() {
        const {found, amount} = validate();
        setErrors(found);
        setFormError(null);
        if (Object.keys(found).length > 0 || amount === null) return;
        const signature = `${from}|${target}|${amount}`;
        if (!keyRef.current || keyRef.current.signature !== signature) {
            keyRef.current = {key: newIdempotencyKey(), signature};
        }
        setPhase('reviewing');
    }

    async function post() {
        const {found, amount} = validate();
        const entry = keyRef.current;
        if (Object.keys(found).length > 0 || amount === null || !entry) {
            setErrors(found);
            setPhase('editing');
            return;
        }
        setPhase('posting');
        setFormError(null);
        setNotifyTimedOut(false);
        setSentKey(entry.key);
        try {
            const transfer = await postTransfer({
                senderAccountNumber: from,
                receiverAccountNumber: target,
                amount
            }, entry.key);
            keyRef.current = null;
            setResult(transfer);
            setAfterBalance(undefined);
            setPhase('done');
            const fresh = await listAccounts(0, 100).catch(() => null);
            setAfterBalance(fresh?.content.find((account) => account.accountNumber === transfer.senderAccountNumber)?.balance ?? null);
            accounts.reload();
        } catch (error) {
            if (error instanceof ApiError && error.status === 409) {
                keyRef.current = null;
                setFormError('This request clashed with an earlier one. Review the details and post again.');
                setPhase('editing');
                return;
            }
            if (error instanceof ApiError && [400, 403, 404].includes(error.status)) {
                setFormError(describeError(error));
                setPhase('reviewing');
                return;
            }
            setFormError(describeError(error));
            setPhase('failed');
        }
    }

    function reset() {
        keyRef.current = null;
        setPhase('editing');
        setTo('');
        setAmountText('');
        setErrors({});
        setFormError(null);
        setResult(null);
        setSentKey(null);
        setAfterBalance(undefined);
        setNotifyTimedOut(false);
    }

    const notifyReceived =
        result !== null && events.some((event) => event.type === 'TRANSFER_SENT' && event.referenceId === result.transferId);

    const steps: Step[] = [
        {
            name: 'VALIDATE',
            state: phase === 'editing' ? 'waiting' : 'done',
            detail: 'account, balance and amount checks'
        },
        {
            name: 'SEND',
            state: phase === 'posting' ? 'active' : phase === 'done' ? 'done' : phase === 'failed' ? 'failed' : 'waiting',
            detail: sentKey ? `idempotency key ${sentKey.slice(0, 8)}\u2026` : 'with an idempotency key',
        },
        {
            name: 'POST ENTRY',
            state: phase === 'done' ? 'done' : 'waiting',
            detail: result ? `transfer #${result.transferId}, debit and credit written` : 'debit and credit written together',
        },
        {
            name: 'UPDATE BALANCE',
            state: phase !== 'done' ? 'waiting' : afterBalance === undefined ? 'active' : 'done',
            detail:
                phase === 'done' && afterBalance !== undefined && afterBalance !== null
                    ? `${formatAmount(afterBalance)} INR remaining`
                    : 'reading the new balance',
        },
        {
            name: 'NOTIFY',
            state: phase !== 'done' ? 'waiting' : notifyReceived ? 'done' : notifyTimedOut ? 'waiting' : 'active',
            detail: notifyReceived
                ? 'live event received'
                : phase === 'done' && notifyTimedOut
                    ? 'not seen yet, check Notifications'
                    : 'waiting for the live event',
        },
    ];

    const locked = phase !== 'editing';

    return (
        <>
            <PageHeader eyebrow="Transfers" title="New transfer"/>
            <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_340px]">
                <div className="min-w-0 space-y-5">
                    {accounts.error && !accounts.data ?
                        <ErrorState error={accounts.error} onRetry={accounts.reload}/> : null}
                    {formError ? <Alert tone="error">{formError}</Alert> : null}

                    {accounts.loading && !accounts.data ? (
                        <Panel flush>
                            <SkeletonRows rows={4}/>
                        </Panel>
                    ) : phase === 'done' && result ? (
                        <Panel title="Transfer posted">
                            <SummaryRow label="Transfer ID" value={`#${result.transferId}`}/>
                            <SummaryRow label="From" value={result.senderAccountNumber}/>
                            <SummaryRow label="To" value={result.receiverAccountNumber}/>
                            <SummaryRow label="Amount" value={`${formatAmount(result.amount)} INR`}/>
                            <SummaryRow label="Posted" value={formatDateTime(result.createdAt)}/>
                            <div className="mt-5">
                                <Button onClick={reset}>New transfer</Button>
                            </div>
                        </Panel>
                    ) : activeAccounts.length === 0 && !accounts.error ? (
                        <EmptyState title="You need an active account to send money">
                            Open an account from the Accounts page. An administrator can fund it with a deposit.
                        </EmptyState>
                    ) : (
                        <Panel title={locked ? 'Review transfer' : 'Transfer details'}>
                            {locked ? (
                                <div>
                                    <SummaryRow label="From" value={from}/>
                                    <SummaryRow label="To" value={target}/>
                                    <SummaryRow label="Amount"
                                                value={`${formatAmount(parseAmountInput(amountText) ?? 0)} INR`}/>
                                    <p className="mt-4 text-xs leading-relaxed text-muted">
                                        If the connection drops, posting again reuses the same idempotency key, so the
                                        money moves at most once.
                                    </p>
                                    <div className="mt-5 flex flex-wrap gap-3">
                                        <Button loading={phase === 'posting'} onClick={post}>
                                            {phase === 'failed' ? 'Retry' : 'Post transfer'}
                                        </Button>
                                        <Button variant="secondary" disabled={phase === 'posting'}
                                                onClick={() => setPhase('editing')}>
                                            Edit
                                        </Button>
                                    </div>
                                </div>
                            ) : (
                                <form
                                    noValidate
                                    className="flex flex-col gap-5"
                                    onSubmit={(event) => {
                                        event.preventDefault();
                                        review();
                                    }}
                                >
                                    <SelectField
                                        label="From account"
                                        value={from}
                                        onChange={(event) => setFrom(event.target.value)}
                                        error={errors.from}
                                        hint={source ? `Balance ${formatAmount(source.balance)} INR` : undefined}
                                    >
                                        {activeAccounts.map((account) => (
                                            <option key={account.id} value={account.accountNumber}>
                                                {account.accountNumber}
                                            </option>
                                        ))}
                                    </SelectField>
                                    <TextField
                                        label="To account number"
                                        value={to}
                                        onChange={(event) => setTo(event.target.value)}
                                        error={errors.to}
                                        autoComplete="off"
                                        spellCheck={false}
                                        placeholder="SR000000000000"
                                    />
                                    <TextField
                                        label="Amount (INR)"
                                        value={amountText}
                                        onChange={(event) => setAmountText(event.target.value)}
                                        error={errors.amount}
                                        inputMode="decimal"
                                        autoComplete="off"
                                        placeholder="0.00"
                                    />
                                    <div>
                                        <Button type="submit">Review transfer</Button>
                                    </div>
                                </form>
                            )}
                        </Panel>
                    )}
                </div>
                <Pipeline steps={steps}/>
            </div>
        </>
    );
}
