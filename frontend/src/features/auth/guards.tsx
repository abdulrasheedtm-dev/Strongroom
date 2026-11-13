import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAppSelector } from '../../app/hooks';
import { FullPageSpinner } from '../../components/Spinner';
import type { Role } from '../../lib/jwt';
import { homeFor } from '../../lib/routes';

export function RequireRole({ role }: { role: Role }) {
  const { status, user } = useAppSelector((state) => state.auth);
  const location = useLocation();

  if (status === 'loading') return <FullPageSpinner />;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (user.role !== role) return <Navigate to={homeFor(user.role)} replace />;
  return <Outlet />;
}

export function PublicOnly() {
  const { status, user } = useAppSelector((state) => state.auth);
  const location = useLocation();

  if (status === 'loading') return <FullPageSpinner />;
  if (user) {
    const from = (location.state as { from?: string } | null)?.from;
    const home = homeFor(user.role);
    return <Navigate to={from && from.startsWith(home) ? from : home} replace />;
  }
  return <Outlet />;
}

export function RootRedirect() {
  const { status, user } = useAppSelector((state) => state.auth);
  if (status === 'loading') return <FullPageSpinner />;
  return <Navigate to={user ? homeFor(user.role) : '/login'} replace />;
}
