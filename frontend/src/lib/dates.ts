const dateTime = new Intl.DateTimeFormat('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
});

const clock = new Intl.DateTimeFormat('en-GB', {hour: '2-digit', minute: '2-digit', second: '2-digit'});

function parse(value: string): Date {
    return new Date(value.replace(/(\.\d{3})\d+/, '$1'));
}

export function formatDateTime(value: string | null): string {
    if (!value) return '\u2014';
    const date = parse(value);
    return Number.isNaN(date.getTime()) ? '\u2014' : dateTime.format(date);
}

export function formatClock(value: string | null): string {
    if (!value) return '\u2014';
    const date = parse(value);
    return Number.isNaN(date.getTime()) ? '\u2014' : clock.format(date);
}

const dayMonth = new Intl.DateTimeFormat('en-GB', {day: 'numeric', month: 'short'});
const dayMonthYear = new Intl.DateTimeFormat('en-GB', {day: 'numeric', month: 'short', year: 'numeric'});

function startOfDay(date: Date): number {
    return new Date(date.getFullYear(), date.getMonth(), date.getDate()).getTime();
}

export interface EventStamp {
    date: string;
    time: string;
    relative: 'Today' | 'Yesterday' | null;
}

export function formatEventStamp(value: string | null, now: Date = new Date()): EventStamp | null {
    if (!value) return null;
    const moment = parse(value);
    if (Number.isNaN(moment.getTime())) return null;
    const daysAgo = Math.round((startOfDay(now) - startOfDay(moment)) / 86_400_000);
    const date = moment.getFullYear() === now.getFullYear() ? dayMonth.format(moment) : dayMonthYear.format(moment);
    return {
        date,
        time: clock.format(moment),
        relative: daysAgo <= 0 ? 'Today' : daysAgo === 1 ? 'Yesterday' : null,
    };
}

export function formatCountdown(totalSeconds: number): string {
    const safe = Math.max(0, Math.floor(totalSeconds));
    const minutes = String(Math.floor(safe / 60)).padStart(2, '0');
    const seconds = String(safe % 60).padStart(2, '0');
    return `${minutes}:${seconds}`;
}

export function greeting(now: Date = new Date()): string {
    const hour = now.getHours();
    if (hour < 12) return 'Good morning';
    if (hour < 18) return 'Good afternoon';
    return 'Good evening';
}
