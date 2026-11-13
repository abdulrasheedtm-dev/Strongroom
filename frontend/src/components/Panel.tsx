import type { ReactNode } from 'react';
import { Label } from './Label';

export function PageHeader({
  eyebrow,
  title,
  action,
}: {
  eyebrow: string;
  title: string;
  action?: ReactNode;
}) {
  return (
    <header className="mb-7 flex flex-wrap items-end justify-between gap-3 border-b border-line pb-4">
      <div>
        <Label>{eyebrow}</Label>
        <h1 className="mt-1.5 text-2xl font-medium">{title}</h1>
      </div>
      {action}
    </header>
  );
}

export function Panel({
  title,
  action,
  children,
  className = '',
  flush = false,
}: {
  title?: string;
  action?: ReactNode;
  children: ReactNode;
  className?: string;
  flush?: boolean;
}) {
  return (
    <section className={`border border-line bg-surface ${className}`}>
      {title ? (
        <div className="flex items-center justify-between gap-3 border-b border-line px-5 py-3.5">
          <Label>{title}</Label>
          {action}
        </div>
      ) : null}
      <div className={flush ? '' : 'p-5'}>{children}</div>
    </section>
  );
}

export function DarkPanel({
  title,
  status,
  subtitle,
  children,
  className = '',
}: {
  title: string;
  status?: ReactNode;
  subtitle?: string;
  children: ReactNode;
  className?: string;
}) {
  return (
    <aside className={`bg-panel p-5 text-panel-text ${className}`}>
      <div className="flex items-center justify-between text-[11px] uppercase tracking-[0.16em]">
        <span className="text-panel-ink">{title}</span>
        {status}
      </div>
      {subtitle ? <div className="mb-4 mt-1.5 text-[11px] text-panel-muted">{subtitle}</div> : <div className="mb-4" />}
      {children}
    </aside>
  );
}
