import type { Role } from './jwt';

export function homeFor(role: Role): string {
  return role === 'ADMIN' ? '/admin' : '/app';
}
