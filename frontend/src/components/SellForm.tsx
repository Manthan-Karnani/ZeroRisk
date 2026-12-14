import { useState, type FormEvent } from "react";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { sellStock, type PortfolioItem } from "../lib/api";
import { inr } from "../lib/money-format";
import { OrderPopup, type OrderStatus } from "./OrderPopup";

interface Props {
  stock: PortfolioItem;
  /** Called after a sale, when the user closes the popup. */
  onSold: () => void;
}

/** Opens under a stock in the portfolio: choose how many shares, see the total, confirm. */
export function SellForm({ stock, onSold }: Props) {
  const { setBalance } = useSignedInUser();
  const [quantity, setQuantity] = useState("1"); // what the user types
  const [status, setStatus] = useState<OrderStatus>("idle"); // what the popup shows
  const [message, setMessage] = useState(""); // the line under the popup's title

  // Runs when the user clicks Confirm or presses Enter. Same steps as in BuyForm.
  async function confirm(event: FormEvent) {
    event.preventDefault(); // stop the browser from reloading the page
    setStatus("processing");
    setMessage(`Selling ${Number(quantity)} ${stock.symbol}`);

    // Starts now and finishes after 2 seconds, so the loading window is always visible for at least that long.
    const twoSeconds = new Promise((done) => setTimeout(done, 2000));

    try {
      // The backend checks the shares and decides the final price.
      const sale = await sellStock(stock.symbol, Number(quantity));
      await twoSeconds;
      setBalance(sale.cashLeft);
      setMessage(`You successfully sold ${sale.quantity} ${sale.symbol} at ${inr.format(sale.pricePerShare)} each.`);
      setStatus("placed");
    } catch (err) {
      await twoSeconds;
      setMessage((err as Error).message); // for example "Not enough shares."
      setStatus("failed");
    }
  }

  // Runs when the user closes the popup.
  function closePopup() {
    setStatus("idle");
    if (status === "placed") onSold(); // sold: the page closes this form and reloads the table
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
          disabled={status === "processing"}
          className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover disabled:cursor-not-allowed disabled:opacity-60"
        >
          Confirm
        </button>
      </div>

      <OrderPopup status={status} successTitle="Congratulations!" message={message} onClose={closePopup} />
    </form>
  );
}
