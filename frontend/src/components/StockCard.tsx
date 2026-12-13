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
          className="rounded-md bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white shadow-md shadow-emerald-600/30 transition-all duration-200 hover:bg-emerald-700 hover:shadow-lg hover:shadow-emerald-600/40 active:shadow-sm focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-600"
        >
          Buy Stock
        </button>
      </div>
    </div>
  );
}
