import { formatAmount } from '../lib/money';

type Tone = 'neutral' | 'credit' | 'debit';

const tones: Record<Tone, string> = {
  neutral: 'text-ink',
  credit: 'text-accent',
  debit: 'text-ink',
};

export function Money({ value, tone = 'neutral', signed = false }: { value: number; tone?: Tone; signed?: boolean }) {
  const prefix = signed ? (tone === 'credit' ? '+ ' : tone === 'debit' ? '\u2212 ' : '') : '';
  return <span className={`tabular-nums ${tones[tone]}`}>{`${prefix}${formatAmount(value)}`}</span>;
}
