import { Link } from 'react-router-dom';

export function NotFound() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-3 px-6 text-center">
      <p className="text-[11px] uppercase tracking-[0.16em] text-muted">404</p>
      <h1 className="text-2xl font-medium">We could not find that page</h1>
      <Link to="/" className="text-xs underline underline-offset-2 hover:text-accent">
        Go back home
      </Link>
    </div>
  );
}
