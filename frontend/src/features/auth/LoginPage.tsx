import {useState} from 'react';
import type {FormEvent} from 'react';
import {Link, useLocation} from 'react-router-dom';
import {ApiError} from '../../api/ApiError';
import {useAppDispatch, useAppSelector} from '../../app/hooks';
import {Alert} from '../../components/Alert';
import {Button} from '../../components/Button';
import {PasswordField, TextField} from '../../components/Input';
import {Label} from '../../components/Label';
import {describeError} from '../../lib/errors';
import {EMAIL_PATTERN} from '../../lib/validation';
import {useAuthPhase} from '../../layouts/AuthLayout';
import {endedReasonCleared} from './authSlice';
import {login} from './authThunks';

const ENDED_MESSAGES = {
    expired: 'Your session has ended. Please sign in again.',
    deactivated: 'This account has been deactivated. Contact support if you think this is a mistake.',
} as const;

interface FieldErrors {
    email?: string;
    password?: string;
}

export function LoginPage() {
    const dispatch = useAppDispatch();
    const location = useLocation();
    const setPhase = useAuthPhase();
    const endedReason = useAppSelector((state) => state.auth.endedReason);
    const flags = location.state as { registered?: boolean; setup?: boolean } | null;

    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
    const [formError, setFormError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        const nextErrors: FieldErrors = {};
        if (!EMAIL_PATTERN.test(email.trim())) nextErrors.email = 'Enter a valid email address.';
        if (!password) nextErrors.password = 'Enter your password.';
        setFieldErrors(nextErrors);
        setFormError(null);
        if (nextErrors.email || nextErrors.password) return;

        setSubmitting(true);
        setPhase('verifying');
        dispatch(endedReasonCleared());
        try {
            await dispatch(login(email.trim(), password));
            setPhase('verified');
        } catch (error) {
            setPhase('rejected');
            if (error instanceof ApiError && error.status === 400) {
                setFieldErrors({email: error.fieldErrors.email, password: error.fieldErrors.password});
            }
            setFormError(describeError(error));
            setSubmitting(false);
        }
    }

    return (
        <div>
            <Label>Sign in</Label>
            <h1 className="mb-6 mt-2 text-2xl font-medium">Enter the room</h1>

            <div className="mb-5 space-y-3">
                {flags?.registered ? <Alert tone="success">Your profile is ready. Sign in to continue.</Alert> : null}
                {flags?.setup ? <Alert tone="success">The first administrator is ready. Sign in with it.</Alert> : null}
                {endedReason ? <Alert tone="warning">{ENDED_MESSAGES[endedReason]}</Alert> : null}
                {formError ? <Alert tone="error">{formError}</Alert> : null}
            </div>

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
                <PasswordField
                    surface="ground"
                    label="Password"
                    autoComplete="current-password"
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                    error={fieldErrors.password}
                />
                <Button type="submit" fullWidth loading={submitting} className="min-h-12 tracking-[0.12em]">
                    Unlock
                </Button>
            </form>

            <div className="mt-7 space-y-2 text-xs text-muted">
                <p>
                    New customer?{' '}
                    <Link to="/register" className="text-ink underline underline-offset-2 hover:text-accent">
                        Create a profile
                    </Link>
                </p>
                <p>
                    Setting up a fresh server?{' '}
                    <Link to="/setup" className="text-ink underline underline-offset-2 hover:text-accent">
                        Create the first administrator
                    </Link>
                </p>
            </div>
        </div>
    );
}
