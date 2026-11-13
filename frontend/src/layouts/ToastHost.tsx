import { useEffect } from 'react';
import { useAppDispatch, useAppSelector } from '../app/hooks';
import { toastDismissed } from '../features/live/liveSlice';

const VISIBLE_MS = 6000;

function ToastItem({ id, title, body }: { id: number; title: string; body: string }) {
  const dispatch = useAppDispatch();

  useEffect(() => {
    const timer = window.setTimeout(() => dispatch(toastDismissed(id)), VISIBLE_MS);
    return () => window.clearTimeout(timer);
  }, [dispatch, id]);

  return (
    <div className="flex w-80 max-w-full items-start justify-between gap-3 border-l-[3px] border-accent-light bg-panel p-4 text-panel-text shadow-lg">
      <div className="min-w-0">
        <div className="text-[11px] uppercase tracking-[0.16em] text-accent-light">{title}</div>
        <div className="mt-1.5 text-xs leading-relaxed text-panel-ink">{body}</div>
      </div>
      <button
        type="button"
        onClick={() => dispatch(toastDismissed(id))}
        aria-label="Dismiss notification"
        className="-mr-1 -mt-1 h-8 w-8 shrink-0 text-lg text-panel-muted hover:text-panel-ink"
      >
        &times;
      </button>
    </div>
  );
}

export function ToastHost() {
  const toasts = useAppSelector((state) => state.live.toasts);
  return (
    <div aria-live="polite" className="pointer-events-none fixed bottom-4 right-4 z-50 flex flex-col gap-3">
      {toasts.map((toast) => (
        <div key={toast.id} className="pointer-events-auto">
          <ToastItem id={toast.id} title={toast.title} body={toast.body} />
        </div>
      ))}
    </div>
  );
}
