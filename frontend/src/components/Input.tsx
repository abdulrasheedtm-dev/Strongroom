import { useId, useState } from 'react';
import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react';

type Surface = 'ground' | 'card';

interface FieldProps {
  label: string;
  error?: string | null;
  hint?: ReactNode;
  surface?: Surface;
}

function controlClass(hasError: boolean, surface: Surface): string {
  const background = surface === 'ground' ? 'bg-surface' : 'bg-bg';
  return `h-12 w-full rounded-none border px-3.5 text-ink placeholder:text-muted/70 focus:outline-2 focus:outline-offset-0 focus:outline-accent ${background} ${hasError ? 'border-danger' : 'border-line'}`;
}

function FieldLabel({ id, children }: { id: string; children: ReactNode }) {
  return (
    <label htmlFor={id} className="mb-2 block text-[11px] uppercase tracking-[0.12em] text-muted">
      {children}
    </label>
  );
}

function FieldMessage({ id, error, hint }: { id: string; error?: string | null; hint?: ReactNode }) {
  if (error) {
    return (
      <p id={`${id}-error`} className="mt-2 text-xs text-danger">
        {error}
      </p>
    );
  }
  if (hint) {
    return (
      <p id={`${id}-hint`} className="mt-2 text-xs text-muted">
        {hint}
      </p>
    );
  }
  return null;
}

function describedBy(id: string, error?: string | null, hint?: ReactNode): string | undefined {
  if (error) return `${id}-error`;
  if (hint) return `${id}-hint`;
  return undefined;
}

type TextFieldProps = FieldProps & Omit<InputHTMLAttributes<HTMLInputElement>, 'id'>;

export function TextField({ label, error, hint, surface = 'card', className = '', ...rest }: TextFieldProps) {
  const id = useId();
  return (
    <div>
      <FieldLabel id={id}>{label}</FieldLabel>
      <input
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy(id, error, hint)}
        className={`${controlClass(Boolean(error), surface)} ${className}`}
        {...rest}
      />
      <FieldMessage id={id} error={error} hint={hint} />
    </div>
  );
}

export function PasswordField({ label, error, hint, surface = 'card', className = '', ...rest }: TextFieldProps) {
  const id = useId();
  const [visible, setVisible] = useState(false);
  return (
    <div>
      <FieldLabel id={id}>{label}</FieldLabel>
      <div className="relative">
        <input
          id={id}
          type={visible ? 'text' : 'password'}
          aria-invalid={error ? true : undefined}
          aria-describedby={describedBy(id, error, hint)}
          className={`${controlClass(Boolean(error), surface)} pr-20 ${className}`}
          {...rest}
        />
        <button
          type="button"
          onClick={() => setVisible((value) => !value)}
          aria-pressed={visible}
          className="absolute inset-y-0 right-0 w-20 text-[11px] uppercase tracking-[0.12em] text-muted hover:text-ink focus-visible:outline-2 focus-visible:outline-accent"
        >
          {visible ? 'Hide' : 'Show'}
        </button>
      </div>
      <FieldMessage id={id} error={error} hint={hint} />
    </div>
  );
}

type SelectFieldProps = FieldProps & Omit<SelectHTMLAttributes<HTMLSelectElement>, 'id'>;

export function SelectField({ label, error, hint, surface = 'card', className = '', children, ...rest }: SelectFieldProps) {
  const id = useId();
  return (
    <div>
      <FieldLabel id={id}>{label}</FieldLabel>
      <select
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy(id, error, hint)}
        className={`${controlClass(Boolean(error), surface)} ${className}`}
        {...rest}
      >
        {children}
      </select>
      <FieldMessage id={id} error={error} hint={hint} />
    </div>
  );
}
