export function BrandMark({ sub = 'LEDGER ROOM' }: { sub?: string }) {
  return (
    <div>
      <div className="text-[15px] font-semibold uppercase tracking-[0.18em] text-panel-ink">Strongroom</div>
      <div className="mt-1 text-[11px] uppercase tracking-[0.1em] text-panel-muted">{sub}</div>
    </div>
  );
}
