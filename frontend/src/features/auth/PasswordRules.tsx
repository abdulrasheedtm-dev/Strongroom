import { evaluatePassword } from '../../lib/validation';

export function PasswordRules({ password }: { password: string }) {
  return (
    <ul className="mt-3 grid gap-1 text-xs" aria-label="Password requirements">
      {evaluatePassword(password).map((rule) => (
        <li key={rule.id} className={rule.passed ? 'text-accent' : 'text-muted'}>
          <span aria-hidden="true">{rule.passed ? '\u25A0' : '\u25A1'}</span> {rule.label}
          <span className="sr-only">{rule.passed ? ' (met)' : ' (not met yet)'}</span>
        </li>
      ))}
    </ul>
  );
}
