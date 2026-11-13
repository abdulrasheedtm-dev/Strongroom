import type { ReactNode } from 'react';

type Tone = 'accent' | 'warn' | 'muted' | 'danger';

const tones: Record<Tone, string> = {
  accent: 'border-accent text-accent',
  warn: 'border-warn text-warn',
  muted: 'border-line text-muted',
  danger: 'border-danger text-danger',
};

export function Chip({ tone = 'muted', children }: { tone?: Tone; children: ReactNode }) {
  return (
    <span className={`inline-block border px-2 py-0.5 text-[11px] uppercase tracking-[0.1em] ${tones[tone]}`}>{children}</span>
  );
}

export function AccountStatusChip({ status }: { status: 'ACTIVE' | 'BLOCKED' | 'CLOSED' }) {
  const tone: Tone = status === 'ACTIVE' ? 'accent' : status === 'BLOCKED' ? 'warn' : 'muted';
  return <Chip tone={tone}>{status}</Chip>;
}
