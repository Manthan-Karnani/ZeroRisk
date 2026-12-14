import { useState, type FormEvent } from "react";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { sellStock, type PortfolioItem } from "../lib/api";
import { inr } from "../lib/money-format";

interface Props {
  stock: PortfolioItem;
  /** Called after a sale, with a message to show. */
  onSold: (message: string) => void;
}

/** Opens under a stock in the portfolio: choose how many shares, see the total, confirm. */
export function SellForm({ stock, onSold }: Props) {
  const { setBalance } = useSignedInUser();
  const [quantity, setQuantity] = useState("1"); // what the user types
  const [loading, setLoading] = useState(false); // true while we wait for the reply
  const [error, setError] = useState(""); // "" = no error

  // Runs when the user clicks Confirm or presses Enter.
  async function confirm(event: FormEvent) {
    event.preventDefault(); // stop the browser from reloading the page
    setLoading(true);
    setError("");

    try {
      // The backend checks the shares and decides the final price.
      const sale = await sellStock(stock.symbol, Number(quantity));
      setBalance(sale.cashLeft);
      onSold(`Sold ${sale.quantity} ${sale.symbol} at ${inr.format(sale.pricePerShare)} each.`);
    } catch (err) {
      setError((err as Error).message); // for example "Not enough shares."
    }

    setLoading(false);
  }

  return (
    <form onSubmit={confirm}>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <label className="text-sm text-ink-secondary">
          Quantity
          <input
            type="number"
            min="1"
            step="1"
            required
            value={quantity}
            onChange={(event) => setQuantity(event.target.value)}
            className="mt-1 block w-28 rounded-md border border-line-strong bg-surface-subtle px-3.5 py-2.5 text-sm text-ink focus:border-brand focus:outline-none"
          />
        </label>

        <div className="text-sm text-ink-secondary">
          <p>
            Estimated total: <span className="font-mono text-ink">{inr.format(stock.price * Number(quantity))}</span>
          </p>
          <p className="mt-1">
            Shares you own: <span className="font-mono text-ink">{stock.quantity}</span>
          </p>
        </div>

        {/* Disabled while selling, so a double click does not sell twice. */}
        <button
          type="submit"
          disabled={loading}
          className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover disabled:cursor-not-allowed disabled:opacity-60"
        >
          {loading ? "Selling..." : "Confirm"}
        </button>
      </div>

      <p role="status" className="mt-3 text-sm text-bear">
        {error}
      </p>
    </form>
  );
}
