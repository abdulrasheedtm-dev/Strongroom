import { useState } from 'react';
import type { FormEvent } from 'react';
import { ApiError } from '../../api/ApiError';
import { createAdmin } from '../../api/admin';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { PasswordField, TextField } from '../../components/Input';
import { PageHeader, Panel } from '../../components/Panel';
import { formatClock } from '../../lib/dates';
import { describeError } from '../../lib/errors';
import { EMAIL_PATTERN, isPasswordValid } from '../../lib/validation';
import { PasswordRules } from '../auth/PasswordRules';

interface FieldErrors {
  email?: string;
  password?: string;
  confirm?: string;
}

interface Created {
  email: string;
  at: string;
}

export function AdminsPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [created, setCreated] = useState<Created[]>([]);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const found: FieldErrors = {};
    if (!EMAIL_PATTERN.test(email.trim())) found.email = 'Enter a valid email address.';
    if (!isPasswordValid(password)) found.password = 'The password does not meet every requirement yet.';
    if (confirm !== password) found.confirm = 'The passwords do not match.';
    setFieldErrors(found);
    setFormError(null);
    if (Object.keys(found).length > 0) return;

    setSubmitting(true);
    try {
      await createAdmin(email.trim(), password);
      setCreated((previous) => [{ email: email.trim().toLowerCase(), at: new Date().toISOString() }, ...previous]);
      setEmail('');
      setPassword('');
      setConfirm('');
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setFieldErrors({ email: 'An account with this email already exists.' });
      } else if (error instanceof ApiError && error.status === 400 && Object.keys(error.fieldErrors).length > 0) {
        setFieldErrors({ email: error.fieldErrors.email, password: error.fieldErrors.password });
      } else {
        setFormError(describeError(error));
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Administrators" title="Add an administrator" />
      <div className="grid items-start gap-6 lg:grid-cols-[minmax(0,420px)_minmax(0,1fr)]">
        <Panel title="New administrator">
          <form noValidate onSubmit={handleSubmit} className="flex flex-col gap-5">
            {formError ? <Alert tone="error">{formError}</Alert> : null}
            <TextField
              label="Email"
              type="email"
              autoComplete="off"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              error={fieldErrors.email}
            />
            <div>
              <PasswordField
                label="Password"
                autoComplete="new-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                error={fieldErrors.password}
              />
              <PasswordRules password={password} />
            </div>
            <PasswordField
              label="Confirm password"
              autoComplete="new-password"
              value={confirm}
              onChange={(event) => setConfirm(event.target.value)}
              error={fieldErrors.confirm}
            />
            <div>
              <Button type="submit" loading={submitting}>
                Create administrator
              </Button>
            </div>
          </form>
        </Panel>

        <Panel title="Created in this session">
          {created.length === 0 ? (
            <p className="text-xs leading-relaxed text-muted">
              Nothing created yet. The server has no endpoint that lists administrators, so this list only shows the ones you add
              while this page stays open.
            </p>
          ) : (
            <ul>
              {created.map((item) => (
                <li key={`${item.email}-${item.at}`} className="flex items-baseline justify-between gap-3 border-t border-line-soft py-3 first:border-t-0 first:pt-0">
                  <span className="break-all">{item.email}</span>
                  <span className="shrink-0 text-xs text-muted">{formatClock(item.at)}</span>
                </li>
              ))}
            </ul>
          )}
        </Panel>
      </div>
    </>
  );
}
