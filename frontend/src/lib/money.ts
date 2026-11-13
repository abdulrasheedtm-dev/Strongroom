const currency = new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
});

const plain = new Intl.NumberFormat('en-IN', {minimumFractionDigits: 2, maximumFractionDigits: 2});

export function formatMoney(amount: number): string {
    return currency.format(amount);
}

export function formatAmount(amount: number): string {
    return plain.format(amount);
}

export function sumMoney(values: number[]): number {
    const paise = values.reduce((total, value) => total + Math.round(value * 100), 0);
    return paise / 100;
}

export function parseAmountInput(raw: string): number | null {
    const trimmed = raw.trim();
    if (!/^\d{1,12}(\.\d{1,2})?$/.test(trimmed)) return null;
    const value = Number(trimmed);
    return value > 0 ? value : null;
}
