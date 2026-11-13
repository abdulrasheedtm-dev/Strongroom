import type {LiveNotification, NotificationType} from '../../api/types';

const TYPES: readonly NotificationType[] = ['TRANSFER_SENT', 'TRANSFER_RECEIVED', 'DEPOSIT_COMPLETED'];

function isType(value: unknown): value is NotificationType {
    return typeof value === 'string' && (TYPES as readonly string[]).includes(value);
}

export function parseLiveNotification(body: string): LiveNotification | null {
    try {
        const data: unknown = JSON.parse(body);
        if (typeof data !== 'object' || data === null) return null;
        const record = data as Record<string, unknown>;
        const notificationId = record.notificationId;
        const userId = record.userId;
        const referenceId = record.referenceId ?? record.transferId;
        const type = record.type;
        const message = record.message;
        const createdAt = record.createdAt;
        if (
            typeof notificationId !== 'number' ||
            typeof userId !== 'number' ||
            typeof referenceId !== 'number' ||
            !isType(type) ||
            typeof message !== 'string' ||
            typeof createdAt !== 'string'
        ) {
            return null;
        }
        return {notificationId, userId, referenceId, type, message, createdAt};
    } catch {
        return null;
    }
}
