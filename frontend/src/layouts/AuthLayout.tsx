import { useState } from 'react';
import { Outlet, useOutletContext } from 'react-router-dom';

export type AuthPhase = 'idle' | 'verifying' | 'verified' | 'rejected';

export interface AuthOutletContext {
  setPhase: (phase: AuthPhase) => void;
}

export function useAuthPhase(): (phase: AuthPhase) => void {
  return useOutletContext<AuthOutletContext>().setPhase;
}

const second: Record<AuthPhase, { text: string; tone: string }> = {
  idle: { text: 'awaiting sign in…', tone: 'text-panel-muted' },
  verifying: { text: 'VERIFYING_CREDENTIALS', tone: 'text-accent-light' },
  verified: { text: 'CREDENTIALS_VERIFIED', tone: 'text-accent-light' },
  rejected: { text: 'CREDENTIALS_REJECTED', tone: 'text-danger-light' },
};

export function AuthLayout() {
  const [phase, setPhase] = useState<AuthPhase>('idle');
  const context: AuthOutletContext = { setPhase };
  const line = second[phase];

  return (
    <div className="flex min-h-screen flex-wrap bg-bg">
      <section className="flex min-w-0 flex-[1_1_480px] flex-col justify-between gap-12 bg-panel p-8 text-panel-text sm:p-12">
        <div>
          <div className="text-lg font-semibold uppercase tracking-[0.2em] text-panel-ink">Strongroom</div>
          <div className="mt-1.5 text-[11px] uppercase tracking-[0.1em] text-panel-muted">Ledger Room</div>
        </div>
        <div className="max-w-[420px]">
          <div className="text-3xl font-medium leading-snug text-panel-ink">Every transfer leaves two entries.</div>
          <p className="mt-4 leading-relaxed text-panel-muted">
            A debit and a credit are written together, and retrying a request never moves money twice.
          </p>
        </div>
        <div className="space-y-1 text-xs leading-loose text-panel-muted" aria-live="polite">
          <div>
            <span className="text-accent-light">#00001</span> &nbsp;SESSION_OPENED
          </div>
          <div className={line.tone}>
            <span className={phase === 'rejected' ? 'text-danger-light' : phase === 'idle' ? 'text-panel-muted' : 'text-accent-light'}>
              #00002
            </span>{' '}
            &nbsp;{line.text}
          </div>
          <div>
            <span className={phase === 'verified' ? 'text-accent-light' : 'text-panel-muted'}>#00003</span> &nbsp;
            {phase === 'verified' ? <span className="text-accent-light">SESSION_STARTED</span> : <span>…</span>}
          </div>
        </div>
      </section>
      <main className="flex min-w-0 flex-[1_1_480px] items-center justify-center p-8 sm:p-12">
        <div className="w-full max-w-[380px]">
          <Outlet context={context} />
        </div>
      </main>
    </div>
  );
}
