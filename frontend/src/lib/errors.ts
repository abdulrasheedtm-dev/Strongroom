import { ApiError } from '../api/ApiError';

export function describeError(error: unknown, fallback = 'Something went wrong. Please try again.'): string {
  if (!(error instanceof ApiError)) return fallback;
  if (error.status === 0) return error.message;
  if (error.status === 429) {
    const wait = error.retryAfterSeconds;
    return wait
      ? `Too many attempts. Try again in ${wait} seconds.`
      : 'Too many attempts. Please wait a moment and try again.';
  }
  if (error.status === 503) return 'The service is temporarily unavailable. Please try again shortly.';
  if (error.status >= 500) return fallback;
  return error.message;
}
