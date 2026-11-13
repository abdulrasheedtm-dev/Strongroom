import type { ReactNode } from 'react';

type Tone = 'error' | 'success' | 'info' | 'warning';

const tones: Record<Tone, string> = {
  error: 'border-danger bg-danger-soft text-danger',
  success: 'border-accent bg-accent-soft text-accent-strong',
  info: 'border-ink bg-surface text-ink',
  warning: 'border-warn bg-warn-soft text-warn',
};

export function Alert({ tone = 'info', children }: { tone?: Tone; children: ReactNode }) {
  return (
    <div role={tone === 'error' ? 'alert' : 'status'} className={`border-l-[3px] px-4 py-3 text-[13px] leading-relaxed ${tones[tone]}`}>
      {children}
    </div>
  );
}
