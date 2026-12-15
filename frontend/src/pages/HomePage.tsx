import { Fragment, useEffect, useState } from "react";
import { SellForm } from "../components/SellForm";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { fetchPortfolio, type PortfolioItem } from "../lib/api";
import { inr, inrSigned } from "../lib/money-format";

/** Green for a profit, red for a loss, normal text when there is neither. */
function profitLossColor(amount: number): string {
  if (amount > 0) return "text-bull";
  if (amount < 0) return "text-bear";
  return "text-ink";
}

/** Portfolio, the page users land on after sign-in (/home). Session check comes from RequireLogin; top bar, sidebar and status bar from AppFrame. */
export function HomePage() {
  useDocumentTitle("ZeroRisk | Portfolio");

  const { user } = useSignedInUser();
  const [stocks, setStocks] = useState<PortfolioItem[]>([]); // the stocks the user owns
  const [loading, setLoading] = useState(true); // true while we wait for the reply
  const [error, setError] = useState(""); // "" = no error
  const [selling, setSelling] = useState(""); // symbol of the stock whose sell form is open ("" = none)

  // Asks the backend which stocks the user owns.
  function loadPortfolio() {
    setError("");
    fetchPortfolio()
      .then((list) => setStocks(list))
      .catch((err) => setError(err instanceof Error ? err.message : "Could not load your portfolio."))
      .finally(() => setLoading(false));
  }

  // Runs once when the page opens.
  useEffect(loadPortfolio, []);

  // Runs after a sale: close the form and load the new quantities.
  function afterSale() {
    setSelling("");
    loadPortfolio();
  }

  // Add up what every stock is worth now, and what the user paid for it.
  let totalValue = 0;
  let totalCost = 0;
  for (const stock of stocks) {
    totalValue += stock.price * stock.quantity;
    totalCost += stock.buyPrice * stock.quantity;
  }
  const netProfitLoss = totalValue - totalCost; // the P/L of all stocks added up
  const netPercent = totalCost > 0 ? (netProfitLoss / totalCost) * 100 : 0; // the same, as a % of what was paid

  return (
    <main id="home-main" className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
          <div className="min-w-0">
            <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Portfolio</p>
            <h1 className="text-3xl font-semibold tracking-tight break-words text-ink">{user.username}</h1>
          </div>

          <div className="flex flex-wrap gap-8">
            <div className="sm:text-right">
              <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Total holdings value</p>
              <p className="font-mono text-2xl text-ink tabular-nums">{loading || error ? "--" : inr.format(totalValue)}</p>
            </div>

            <div className="sm:text-right">
              <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Net P/L</p>
              <p className={`font-mono text-2xl tabular-nums ${profitLossColor(netProfitLoss)}`}>
                {loading || error ? "--" : `${inrSigned.format(netProfitLoss)} (${netPercent > 0 ? "+" : ""}${netPercent.toFixed(2)}%)`}
              </p>
            </div>
          </div>
        </div>

        {/* Only one of these four is shown at a time. */}
        {loading && <p className="text-sm text-ink-secondary">Loading...</p>}

        {error && <p className="text-sm text-bear">{error}</p>}

        {!loading && !error && stocks.length === 0 && (
          <p className="py-16 text-center text-xl font-semibold text-ink">START YOUR INVESTING JOURNEY NOW WITH ZeroRisk</p>
        )}

        {stocks.length > 0 && (
          <div className="overflow-x-auto rounded-md border border-line bg-surface">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-line bg-surface-subtle font-mono text-[11px] tracking-wider text-ink uppercase">
                <tr>
                  <th scope="col" className="px-5 py-3 font-medium">Stock</th>
                  <th scope="col" className="px-5 py-3 text-right font-medium">Buy price</th>
                  <th scope="col" className="px-5 py-3 text-right font-medium">Current price</th>
                  <th scope="col" className="px-5 py-3 text-right font-medium">Quantity</th>
                  <th scope="col" className="px-5 py-3 text-right font-medium">P/L</th>
                  <th scope="col" aria-label="Sell" className="px-5 py-3"></th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {stocks.map((stock) => {
                  const profitLoss = (stock.price - stock.buyPrice) * stock.quantity;
                  const isSelling = selling === stock.symbol;
                  return (
                    <Fragment key={stock.symbol}>
                      <tr>
                        <td className="px-5 py-4">
                          <p className="font-semibold text-ink">{stock.symbol}</p>
                          <p className="text-ink-secondary">{stock.name}</p>
                        </td>
                        <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{inr.format(stock.buyPrice)}</td>
                        <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{inr.format(stock.price)}</td>
                        <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{stock.quantity}</td>
                        <td className={`px-5 py-4 text-right font-mono whitespace-nowrap tabular-nums ${profitLossColor(profitLoss)}`}>
                          {inrSigned.format(profitLoss)}
                        </td>
                        <td className="px-5 py-4 text-right">
                          <button
                            type="button"
                            onClick={() => setSelling(isSelling ? "" : stock.symbol)}
                            aria-expanded={isSelling}
                            aria-label={`Sell ${stock.symbol}`}
                            className="rounded-md bg-red-600 px-4 py-2 text-sm font-semibold whitespace-nowrap text-white transition-colors hover:bg-red-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-red-600"
                          >
                            Sell Stock
                          </button>
                        </td>
                      </tr>

                      {/* The sell form gets its own row, as wide as the whole table (6 columns). */}
                      {isSelling && (
                        <tr>
                          <td colSpan={6} className="px-5 py-4">
                            <SellForm stock={stock} onSold={afterSale} />
                          </td>
                        </tr>
                      )}
                    </Fragment>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </main>
  );
}
