import { useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ApiError } from '../../api/ApiError';
import * as authApi from '../../api/auth';
import { Alert } from '../../components/Alert';
import { Button } from '../../components/Button';
import { PasswordField, TextField } from '../../components/Input';
import { Label } from '../../components/Label';
import { describeError } from '../../lib/errors';
import { EMAIL_PATTERN, isPasswordValid } from '../../lib/validation';
import { PasswordRules } from './PasswordRules';

interface FieldErrors {
  key?: string;
  email?: string;
  password?: string;
  confirm?: string;
}

export function SetupPage() {
  const navigate = useNavigate();
  const [key, setKey] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [alreadyDone, setAlreadyDone] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const nextErrors: FieldErrors = {};
    if (!key.trim()) nextErrors.key = 'Enter the setup key from the server configuration.';
    if (!EMAIL_PATTERN.test(email.trim())) nextErrors.email = 'Enter a valid email address.';
    if (!isPasswordValid(password)) nextErrors.password = 'Your password does not meet every requirement yet.';
    if (confirm !== password) nextErrors.confirm = 'The passwords do not match.';
    setFieldErrors(nextErrors);
    setFormError(null);
    setAlreadyDone(false);
    if (Object.keys(nextErrors).length > 0) return;

    setSubmitting(true);
    try {
      await authApi.bootstrapAdmin(key.trim(), email.trim(), password);
      navigate('/login', { replace: true, state: { setup: true } });
    } catch (error) {
      if (error instanceof ApiError && error.status === 400 && /already been created/i.test(error.message)) {
        setAlreadyDone(true);
      } else if (error instanceof ApiError && error.status === 400 && /secret key/i.test(error.message)) {
        setFieldErrors({ key: 'That setup key is not correct.' });
      } else if (error instanceof ApiError && error.status === 400 && Object.keys(error.fieldErrors).length > 0) {
        setFieldErrors({ email: error.fieldErrors.email, password: error.fieldErrors.password });
      } else {
        setFormError(describeError(error));
      }
      setSubmitting(false);
    }
  }

  return (
    <div>
      <Label>First-time setup</Label>
      <h1 className="mb-2 mt-2 text-2xl font-medium">Create the first administrator</h1>
      <p className="mb-6 text-xs leading-relaxed text-muted">
        This works once per server. The setup key comes from the server configuration. Later administrators are created from inside
        the admin area.
      </p>

      <div className="mb-5 space-y-3">
        {alreadyDone ? (
          <Alert tone="warning">
            Setup is already complete. <Link to="/login" className="underline">Sign in</Link> with the administrator account.
          </Alert>
        ) : null}
        {formError ? <Alert tone="error">{formError}</Alert> : null}
      </div>

      <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-5">
        <PasswordField
          surface="ground"
          label="Setup key"
          autoComplete="off"
          value={key}
          onChange={(event) => setKey(event.target.value)}
          error={fieldErrors.key}
        />
        <TextField
          surface="ground"
          label="Administrator email"
          type="email"
          autoComplete="email"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          error={fieldErrors.email}
        />
        <div>
          <PasswordField
            surface="ground"
            label="Password"
            autoComplete="new-password"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            error={fieldErrors.password}
          />
          <PasswordRules password={password} />
        </div>
        <PasswordField
          surface="ground"
          label="Confirm password"
          autoComplete="new-password"
          value={confirm}
          onChange={(event) => setConfirm(event.target.value)}
          error={fieldErrors.confirm}
        />
        <Button type="submit" fullWidth loading={submitting} className="min-h-12 tracking-[0.12em]">
          Create administrator
        </Button>
      </form>

      <p className="mt-7 text-xs text-muted">
        Back to{' '}
        <Link to="/login" className="text-ink underline underline-offset-2 hover:text-accent">
          sign in
        </Link>
      </p>
    </div>
  );
}
