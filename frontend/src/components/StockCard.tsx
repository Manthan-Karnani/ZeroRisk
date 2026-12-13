import type { StockPrice } from "../lib/api";
import { inr } from "../lib/money-format";

/** One stock: symbol and company name on the left, price and Buy button on the right. */
export function StockCard({ stock }: { stock: StockPrice }) {
  return (
    <div className="flex items-center justify-between gap-4 rounded-md border border-line bg-surface p-5">
      <div>
        <p className="font-semibold text-ink">{stock.symbol}</p>
        <p className="text-sm text-ink-secondary">{stock.name}</p>
      </div>
      <div className="flex flex-wrap items-center justify-end gap-x-5 gap-y-2">
        <p className="font-mono text-xl text-ink">{inr.format(stock.price)}</p>
        {/* Placeholder, not functional yet: buying comes with the trading backend. */}
        <button
          type="button"
          aria-label={`Buy ${stock.symbol}`}
          className="rounded-md bg-brand px-5 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
        >
          Buy Stock
        </button>
      </div>
    </div>
  );
}
