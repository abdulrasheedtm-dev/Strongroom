import {useState} from 'react';

export function CopyButton({value}: { value: string }) {
    const [copied, setCopied] = useState(false);

    async function copy() {
        try {
            await navigator.clipboard.writeText(value);
            setCopied(true);
            window.setTimeout(() => setCopied(false), 1500);
        } catch {
        }
    }

    return (
        <button
            type="button"
            onClick={copy}
            aria-label={`Copy account number ${value}`}
            className="text-[11px] uppercase tracking-[0.12em] text-muted hover:text-ink"
        >
            {copied ? 'Copied' : 'Copy'}
        </button>
    );
}
