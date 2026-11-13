import {useState} from 'react';
import {MonitorIcon, MoonIcon, SunIcon} from './icons';

type Theme = 'system' | 'light' | 'dark';

const STORAGE_KEY = 'strongroom.theme';
const order: Theme[] = ['system', 'light', 'dark'];

function readTheme(): Theme {
    try {
        const saved = localStorage.getItem(STORAGE_KEY);
        return saved === 'light' || saved === 'dark' ? saved : 'system';
    } catch {
        return 'system';
    }
}

function applyTheme(theme: Theme): void {
    if (theme === 'system') {
        delete document.documentElement.dataset.theme;
    } else {
        document.documentElement.dataset.theme = theme;
    }
    try {
        if (theme === 'system') localStorage.removeItem(STORAGE_KEY);
        else localStorage.setItem(STORAGE_KEY, theme);
    } catch {
    }
}

export function ThemeToggle() {
    const [theme, setTheme] = useState<Theme>(readTheme);

    function cycle() {
        const next = order[(order.indexOf(theme) + 1) % order.length] ?? 'system';
        applyTheme(next);
        setTheme(next);
    }

    const label = theme === 'system' ? 'System theme' : theme === 'light' ? 'Light theme' : 'Dark theme';

    return (
        <button
            type="button"
            onClick={cycle}
            aria-label={`${label}. Switch theme`}
            title={label}
            className="inline-flex h-9 w-9 items-center justify-center rounded-md text-muted hover:bg-sunken hover:text-ink focus-visible:outline-2 focus-visible:outline-accent"
        >
            {theme === 'system' ? <MonitorIcon/> : theme === 'light' ? <SunIcon/> : <MoonIcon/>}
        </button>
    );
}
