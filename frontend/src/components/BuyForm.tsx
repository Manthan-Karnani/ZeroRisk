import { useState, type FormEvent } from "react";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { buyStock, type StockPrice } from "../lib/api";
import { inr } from "../lib/money-format";

/** Opens under a stock: choose how many shares, see the total, confirm. */
export function BuyForm({ stock }: { stock: StockPrice }) {
  const { user, setBalance } = useSignedInUser();
  const [quantity, setQuantity] = useState("1"); // what the user types
  const [loading, setLoading] = useState(false); // true while we wait for the reply
  const [success, setSuccess] = useState(""); // "" = nothing bought yet
  const [error, setError] = useState(""); // "" = no error

  // Runs when the user clicks Confirm or presses Enter.
  async function confirm(event: FormEvent) {
    event.preventDefault(); // stop the browser from reloading the page
    setLoading(true);
    setSuccess("");
    setError("");

    try {
      // The backend checks the balance and decides the final price.
      const purchase = await buyStock(stock.symbol, Number(quantity));
      setBalance(purchase.cashLeft);
      setSuccess(`Bought ${purchase.quantity} ${purchase.symbol} at ${inr.format(purchase.pricePerShare)} each.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not buy the stock.");
    }

    setLoading(false);
  }

  return (
    <form onSubmit={confirm} className="mt-5 border-t border-line pt-5">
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
            Available balance: <span className="font-mono text-ink">{inr.format(user.balance)}</span>
          </p>
        </div>

        {/* Disabled while buying, so a double click does not buy twice. */}
        <button
          type="submit"
          disabled={loading}
          className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover disabled:cursor-not-allowed disabled:opacity-60"
        >
          {loading ? "Buying..." : "Confirm"}
        </button>
      </div>

      <p role="status" className={`mt-3 text-sm ${error ? "text-bear" : "text-bull"}`}>
        {error || success}
      </p>
    </form>
  );
}
