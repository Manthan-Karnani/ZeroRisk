import { useState, type FormEvent } from "react";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { buyStock, type StockPrice } from "../lib/api";
import { inr } from "../lib/money-format";
import { OrderPopup, type OrderStatus } from "./OrderPopup";

/** Opens under a stock: choose how many shares, see the total, confirm. */
export function BuyForm({ stock }: { stock: StockPrice }) {
  const { user, setBalance } = useSignedInUser();
  const [quantity, setQuantity] = useState("1"); // what the user types
  const [status, setStatus] = useState<OrderStatus>("idle"); // what the popup shows
  const [message, setMessage] = useState(""); // the line under the popup's title

  // Runs when the user clicks Confirm or presses Enter.
  async function confirm(event: FormEvent) {
    event.preventDefault(); // stop the browser from reloading the page
    setStatus("processing");
    setMessage(`Buying ${Number(quantity)} ${stock.symbol}`);

    // Starts now and finishes after 2 seconds, so the loading window is always visible for at least that long.
    const twoSeconds = new Promise((done) => setTimeout(done, 2000));

    try {
      // The backend checks the balance and decides the final price.
      const purchase = await buyStock(stock.symbol, Number(quantity));
      await twoSeconds;
      setBalance(purchase.cashLeft);
      setMessage(`Bought ${purchase.quantity} ${purchase.symbol} at ${inr.format(purchase.pricePerShare)} each.`);
      setStatus("placed");
    } catch (err) {
      await twoSeconds;
      setMessage((err as Error).message); // for example "Insufficient balance."
      setStatus("failed");
    }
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
          disabled={status === "processing"}
          className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover disabled:cursor-not-allowed disabled:opacity-60"
        >
          Confirm
        </button>
      </div>

      <OrderPopup status={status} successTitle="Order placed" message={message} onClose={() => setStatus("idle")} />
    </form>
  );
}
