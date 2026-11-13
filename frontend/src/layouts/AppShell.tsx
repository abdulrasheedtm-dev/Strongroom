import { useState } from 'react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAppDispatch, useAppSelector } from '../app/hooks';
import { BrandMark } from '../components/BrandMark';
import { Button } from '../components/Button';
import { logout } from '../features/auth/authThunks';
import { useApiStatus } from '../features/live/useApiStatus';
import { SessionClock } from './SessionClock';
import { ToastHost } from './ToastHost';

export interface NavItem {
  to: string;
  label: string;
  end?: boolean;
  badge?: number;
}

function Badge({ count }: { count: number }) {
  if (count <= 0) return null;
  return (
    <span className="ml-auto bg-accent-light px-1.5 py-0.5 text-[11px] font-semibold text-panel" aria-label={`${count} unread`}>
      {count > 99 ? '99+' : count}
    </span>
  );
}

export function AppShell({ items, areaLabel }: { items: NavItem[]; areaLabel: string }) {
  const dispatch = useAppDispatch();
  const user = useAppSelector((state) => state.auth.user);
  const apiStatus = useApiStatus();
  const [menuOpen, setMenuOpen] = useState(false);
  const [signingOut, setSigningOut] = useState(false);

  async function handleSignOut() {
    setSigningOut(true);
    await dispatch(logout());
  }

  const nav = (
    <nav aria-label={`${areaLabel} navigation`} className="flex flex-col gap-1.5">
      {items.map((item, index) => (
        <NavLink
          key={item.to}
          to={item.to}
          end={item.end}
          onClick={() => setMenuOpen(false)}
          className={({ isActive }) =>
            `flex min-h-11 items-center gap-3 border-l-2 px-3 py-2.5 no-underline transition-colors ${
              isActive
                ? 'border-accent-light bg-panel-raised text-panel-ink'
                : 'border-transparent text-panel-text hover:bg-panel-raised'
            }`
          }
        >
          {({ isActive }) => (
            <>
              <span className={isActive ? 'text-accent-light' : 'text-panel-muted'}>{String(index + 1).padStart(2, '0')}</span>
              {item.label}
              {item.badge ? <Badge count={item.badge} /> : null}
            </>
          )}
        </NavLink>
      ))}
    </nav>
  );

  const footer = (
    <div className="space-y-4 text-[11px] leading-relaxed text-panel-muted">
      <div className="space-y-1">
        <SessionClock />
        <div>
          API{' '}
          {apiStatus === 'online' ? (
            <span className="text-accent-light">&#9679; ONLINE</span>
          ) : apiStatus === 'offline' ? (
            <span className="text-danger-light">&#9675; OFFLINE</span>
          ) : (
            <span>&#9675; CHECKING</span>
          )}
        </div>
      </div>
      <div className="border-t border-panel-line pt-4">
        <div className="truncate text-xs text-panel-text" title={user?.email}>
          {user?.email}
        </div>
        <div className="mb-3 mt-0.5 uppercase tracking-[0.12em]">{areaLabel}</div>
        <button
          type="button"
          onClick={handleSignOut}
          disabled={signingOut}
          className="min-h-11 w-full border border-panel-line text-xs uppercase tracking-[0.12em] text-panel-text hover:bg-panel-raised disabled:opacity-50"
        >
          {signingOut ? 'Signing out\u2026' : 'Sign out'}
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen lg:flex">
      <aside className="sticky top-0 hidden h-screen w-[220px] shrink-0 flex-col gap-8 bg-panel px-5 py-7 lg:flex">
        <BrandMark sub={`LEDGER ROOM / ${areaLabel.toUpperCase()}`} />
        <div className="flex-1">{nav}</div>
        {footer}
      </aside>

      <div className="bg-panel lg:hidden">
        <div className="flex items-center justify-between px-5 py-4">
          <BrandMark sub={`LEDGER ROOM / ${areaLabel.toUpperCase()}`} />
          <Button
            variant="ghost"
            size="sm"
            onClick={() => setMenuOpen((open) => !open)}
            aria-expanded={menuOpen}
            className="!text-panel-text"
          >
            {menuOpen ? 'Close' : 'Menu'}
          </Button>
        </div>
        {menuOpen ? (
          <div className="space-y-8 border-t border-panel-line px-5 py-5">
            {nav}
            {footer}
          </div>
        ) : null}
      </div>

      <main className="min-w-0 flex-1 px-5 py-8 sm:px-9">
        <div className="mx-auto max-w-[1200px]">
          <Outlet />
        </div>
      </main>
      <ToastHost />
    </div>
  );
}
