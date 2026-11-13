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
  email?: string;
  password?: string;
  confirm?: string;
}

export function RegisterPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const nextErrors: FieldErrors = {};
    if (!EMAIL_PATTERN.test(email.trim())) nextErrors.email = 'Enter a valid email address.';
    if (!isPasswordValid(password)) nextErrors.password = 'Your password does not meet every requirement yet.';
    if (confirm !== password) nextErrors.confirm = 'The passwords do not match.';
    setFieldErrors(nextErrors);
    setFormError(null);
    if (nextErrors.email || nextErrors.password || nextErrors.confirm) return;

    setSubmitting(true);
    try {
      await authApi.register(email.trim(), password);
      navigate('/login', { replace: true, state: { registered: true } });
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setFieldErrors({ email: 'A profile with this email already exists.' });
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
      <Label>Register</Label>
      <h1 className="mb-2 mt-2 text-2xl font-medium">Create your profile</h1>
      <p className="mb-6 text-xs leading-relaxed text-muted">
        This creates a customer profile. Administrators are created by an existing administrator.
      </p>

      {formError ? (
        <div className="mb-5">
          <Alert tone="error">{formError}</Alert>
        </div>
      ) : null}

      <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-5">
        <TextField
          surface="ground"
          label="Email"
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
          Create profile
        </Button>
      </form>

      <p className="mt-7 text-xs text-muted">
        Already registered?{' '}
        <Link to="/login" className="text-ink underline underline-offset-2 hover:text-accent">
          Sign in
        </Link>
      </p>
    </div>
  );
}
