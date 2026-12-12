import type { StockPrice } from "../lib/api";
import { inr } from "../lib/money-format";

/** One stock: symbol and company name on the left, price on the right. */
export function StockCard({ stock }: { stock: StockPrice }) {
  return (
    <div className="flex items-center justify-between gap-4 rounded-md border border-line bg-surface p-5">
      <div>
        <p className="font-semibold text-ink">{stock.symbol}</p>
        <p className="text-sm text-ink-secondary">{stock.name}</p>
      </div>
      <p className="font-mono text-xl text-ink">{inr.format(stock.price)}</p>
    </div>
  );
}
