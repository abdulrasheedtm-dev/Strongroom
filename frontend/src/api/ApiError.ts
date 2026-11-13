export class ApiError extends Error {
    status: number;
    title: string;
    fieldErrors: Record<string, string>;
    retryAfterSeconds: number | null;

    constructor(status: number, title: string, message: string, retryAfterSeconds: number | null = null) {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.title = title;
        this.retryAfterSeconds = retryAfterSeconds;
        this.fieldErrors = {};
        const match = /^([A-Za-z0-9_.]+):(.+)$/.exec(message);
        const field = match?.[1];
        const text = match?.[2];
        if (status === 400 && field && text) {
            this.fieldErrors[field] = text.trim();
        }
    }
}
