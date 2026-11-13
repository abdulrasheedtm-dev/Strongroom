import { AppShell } from './AppShell';
import type { NavItem } from './AppShell';

const items: NavItem[] = [
  { to: '/admin', label: 'Customers', end: true },
  { to: '/admin/admins', label: 'Administrators' },
  { to: '/admin/system', label: 'System' },
];

export function AdminLayout() {
  return <AppShell items={items} areaLabel="Admin" />;
}
