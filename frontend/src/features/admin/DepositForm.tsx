import {useRef, useState} from 'react';
import type {FormEvent} from 'react';
import {ApiError} from '../../api/ApiError';
import {depositToAccount} from '../../api/admin';
import type {Account} from '../../api/types';
import {Alert} from '../../components/Alert';
import {Button} from '../../components/Button';
import {SelectField, TextField} from '../../components/Input';
import {Panel} from '../../components/Panel';
import {describeError} from '../../lib/errors';
import {formatAmount, parseAmountInput} from '../../lib/money';
import {newIdempotencyKey} from '../../lib/uuid';

interface Errors {
    account?: string;
    amount?: string;
    reference?: string;
}

export function DepositForm({accounts, onDeposited}: { accounts: Account[]; onDeposited: () => void }) {
    const active = accounts.filter((account) => account.status === 'ACTIVE');
    const [accountId, setAccountId] = useState('');
    const [amountText, setAmountText] = useState('');
    const [reference, setReference] = useState('');
    const [errors, setErrors] = useState<Errors>({});
    const [formError, setFormError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);
    const keyRef = useRef<{ key: string; signature: string } | null>(null);

    const selectedId = accountId || String(active[0]?.id ?? '');

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        const found: Errors = {};
        const account = active.find((item) => String(item.id) === selectedId);
        if (!account) found.account = 'Choose an active account.';
        const amount = parseAmountInput(amountText);
        if (amount === null) found.amount = 'Enter an amount above zero with at most two decimals.';
        const trimmedReference = reference.trim();
        if (!trimmedReference) found.reference = 'Enter a funding reference.';
        else if (trimmedReference.length > 100) found.reference = 'Keep the reference to 100 characters.';
        setErrors(found);
        setFormError(null);
        setSuccess(null);
        if (!account || amount === null || Object.keys(found).length > 0) return;

        const signature = `${account.id}|${amount}|${trimmedReference}`;
        if (!keyRef.current || keyRef.current.signature !== signature) {
            keyRef.current = {key: newIdempotencyKey(), signature};
        }

        setSubmitting(true);
        try {
            const deposit = await depositToAccount(account.id, {
                amount,
                fundingReference: trimmedReference
            }, keyRef.current.key);
            keyRef.current = null;
            setSuccess(`Deposit #${deposit.depositId} credited ${formatAmount(deposit.amount)} INR to ${deposit.accountNumber}.`);
            setAmountText('');
            setReference('');
            onDeposited();
        } catch (error) {
            if (error instanceof ApiError && error.status === 409) keyRef.current = null;
            setFormError(describeError(error));
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <Panel title="Deposit funds">
            {active.length === 0 ? (
                <p className="text-xs leading-relaxed text-muted">This customer has no active account to deposit
                    into.</p>
            ) : (
                <form noValidate onSubmit={handleSubmit} className="flex flex-col gap-5">
                    {success ? <Alert tone="success">{success}</Alert> : null}
                    {formError ? <Alert tone="error">{formError}</Alert> : null}
                    <SelectField label="Account" value={selectedId}
                                 onChange={(event) => setAccountId(event.target.value)} error={errors.account}>
                        {active.map((account) => (
                            <option key={account.id} value={account.id}>
                                {account.accountNumber}
                            </option>
                        ))}
                    </SelectField>
                    <TextField
                        label="Amount (INR)"
                        value={amountText}
                        onChange={(event) => setAmountText(event.target.value)}
                        error={errors.amount}
                        inputMode="decimal"
                        autoComplete="off"
                        placeholder="0.00"
                    />
                    <TextField
                        label="Funding reference"
                        value={reference}
                        onChange={(event) => setReference(event.target.value)}
                        error={errors.reference}
                        maxLength={100}
                        autoComplete="off"
                        hint="Shown on the customer's deposit notification."
                    />
                    <div>
                        <Button type="submit" loading={submitting}>
                            Post deposit
                        </Button>
                    </div>
                </form>
            )}
        </Panel>
    );
}
