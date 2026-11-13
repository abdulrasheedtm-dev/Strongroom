import { createBrowserRouter } from 'react-router-dom';
import { AccountsPage } from '../features/accounts/AccountsPage';
import { OverviewPage } from '../features/accounts/OverviewPage';
import { AdminsPage } from '../features/admin/AdminsPage';
import { CustomerDetailPage } from '../features/admin/CustomerDetailPage';
import { CustomersPage } from '../features/admin/CustomersPage';
import { SystemPage } from '../features/admin/SystemPage';
import { PublicOnly, RequireRole, RootRedirect } from '../features/auth/guards';
import { LoginPage } from '../features/auth/LoginPage';
import { RegisterPage } from '../features/auth/RegisterPage';
import { SetupPage } from '../features/auth/SetupPage';
import { LedgerPage } from '../features/ledger/LedgerPage';
import { NotificationsPage } from '../features/notifications/NotificationsPage';
import { TransferPage } from '../features/transfers/TransferPage';
import { AdminLayout } from '../layouts/AdminLayout';
import { AuthLayout } from '../layouts/AuthLayout';
import { CustomerLayout } from '../layouts/CustomerLayout';
import { NotFound } from '../pages/NotFound';

export const router = createBrowserRouter([
  {
    element: <PublicOnly />,
    children: [
      {
        element: <AuthLayout />,
        children: [
          { path: '/login', element: <LoginPage /> },
          { path: '/register', element: <RegisterPage /> },
          { path: '/setup', element: <SetupPage /> },
        ],
      },
    ],
  },
  {
    path: '/app',
    element: <RequireRole role="CUSTOMER" />,
    children: [
      {
        element: <CustomerLayout />,
        children: [
          { index: true, element: <OverviewPage /> },
          { path: 'accounts', element: <AccountsPage /> },
          { path: 'transfer', element: <TransferPage /> },
          { path: 'ledger', element: <LedgerPage /> },
          { path: 'notifications', element: <NotificationsPage /> },
        ],
      },
    ],
  },
  {
    path: '/admin',
    element: <RequireRole role="ADMIN" />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { index: true, element: <CustomersPage /> },
          { path: 'customers/:userId', element: <CustomerDetailPage /> },
          { path: 'admins', element: <AdminsPage /> },
          { path: 'system', element: <SystemPage /> },
        ],
      },
    ],
  },
  { path: '/', element: <RootRedirect /> },
  { path: '*', element: <NotFound /> },
]);
