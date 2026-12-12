import { useState, type FormEvent } from "react";
import { StockCard } from "../components/StockCard";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { fetchStock, type StockPrice } from "../lib/api";

export function MarketPage() {
  useDocumentTitle("ZeroRisk | Market");

  const [symbol, setSymbol] = useState(""); // what the user types
  const [stock, setStock] = useState<StockPrice | null>(null); // the stock we found (null = none)
  const [loading, setLoading] = useState(false); // true while we wait for the reply
  const [message, setMessage] = useState("Type an NSE symbol, for example RELIANCE, TCS or INFY.");

  // Runs when the user clicks Search or presses Enter.
  async function search(event: FormEvent) {
    event.preventDefault(); // stop the browser from reloading the page
    setLoading(true);
    setStock(null);
    setMessage("");

    try {
      setStock(await fetchStock(symbol));
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Could not get the price.");
    }

    setLoading(false);
  }

  return (
    <main className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        <form onSubmit={search} className="mb-6 flex gap-3">
          <input
            type="text"
            value={symbol}
            onChange={(event) => setSymbol(event.target.value)}
            placeholder="Search a stock"
            aria-label="Stock symbol"
            required
            className="min-w-0 flex-1 rounded-md border border-line-strong bg-surface-subtle px-3.5 py-2.5 text-sm text-ink placeholder:text-ink-muted focus:border-brand focus:outline-none"
          />
          <button
            type="submit"
            disabled={loading}
            className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover disabled:cursor-not-allowed disabled:opacity-60"
          >
            {loading ? "Searching..." : "Search"}
          </button>
        </form>

        <p className="text-sm text-ink-secondary" role="status">
          {message}
        </p>

        {/* Shown only when a stock was found. */}
        {stock && <StockCard stock={stock} />}
      </div>
    </main>
  );
}
