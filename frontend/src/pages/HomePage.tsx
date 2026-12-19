import { Fragment, useEffect, useState } from "react";
import { Link } from "react-router";
import { SellForm } from "../components/SellForm";
import { Skeleton } from "../components/Skeleton";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { fetchPortfolio, type PortfolioItem } from "../lib/api";
import { zr, zrSigned } from "../lib/money-format";

/** Green for a profit, red for a loss, normal text when there is neither. */
function profitLossColor(amount: number): string {
  if (amount > 0) return "text-bull";
  if (amount < 0) return "text-bear";
  return "text-ink";
}

/** Grey placeholder shaped like the holdings table, shown while the portfolio loads. */
function HoldingsSkeleton() {
  // Different widths per row, so it looks like real names rather than a grid of identical boxes.
  const nameWidths = ["w-28", "w-36", "w-24", "w-32"];
  return (
    <>
      <Skeleton className="mb-3 h-3 w-20" />
      <div className="overflow-hidden rounded-xl border border-line bg-surface">
        <div className="flex items-center gap-5 border-b border-line px-5 py-4">
          <Skeleton className="h-3 w-12" />
          <Skeleton className="ml-auto h-3 w-16" />
          <Skeleton className="hidden h-3 w-20 sm:block" />
          <Skeleton className="hidden h-3 w-14 sm:block" />
          <Skeleton className="h-3 w-10" />
        </div>
        <div className="divide-y divide-line">
          {nameWidths.map((width) => (
            <div key={width} className="flex items-center gap-5 px-5 py-4">
              <div className="space-y-2">
                <Skeleton className="h-4 w-14" />
                <Skeleton className={`h-3 ${width}`} />
              </div>
              <Skeleton className="ml-auto h-4 w-20" />
              <Skeleton className="hidden h-4 w-20 sm:block" />
              <Skeleton className="hidden h-4 w-10 sm:block" />
              <Skeleton className="h-4 w-16" />
              <Skeleton className="h-9 w-24" />
            </div>
          ))}
        </div>
      </div>
    </>
  );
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
        {/* Page heading */}
        <div className="mb-6">
          <p className="mb-1 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Portfolio</p>
          <h1 className="text-3xl font-semibold tracking-tight break-words text-ink">{user.username}</h1>
        </div>

        {/* Two summary cards side by side (stacked on phones) */}
        <div className="mb-10 grid gap-4 sm:grid-cols-2">
          <div className="rounded-xl border border-line bg-surface p-5">
            <p className="font-mono text-[11px] tracking-widest text-ink-muted uppercase">Total holdings value</p>
            <p className="mt-3 font-mono text-2xl font-semibold text-ink tabular-nums">{loading ? <Skeleton className="h-8 w-40" /> : error ? "--" : zr(totalValue)}</p>
          </div>

          <div className="rounded-xl border border-line bg-surface p-5">
            <p className="font-mono text-[11px] tracking-widest text-ink-muted uppercase">Net P/L</p>
            <p className={`mt-3 font-mono text-2xl font-semibold tabular-nums ${profitLossColor(netProfitLoss)}`}>
              {loading ? <Skeleton className="h-8 w-52" /> : error ? "--" : `${zrSigned(netProfitLoss)} (${netPercent > 0 ? "+" : ""}${netPercent.toFixed(2)}%)`}
            </p>
          </div>
        </div>

        {/* Only one of these four is shown at a time. */}
        {loading && (
          <div role="status" aria-live="polite">
            <span className="sr-only">Loading your portfolio...</span>
            <HoldingsSkeleton />
          </div>
        )}

        {error && <p className="rounded-lg border border-bear/30 bg-bear-tint px-4 py-3 text-sm text-bear">{error}</p>}

        {!loading && !error && stocks.length === 0 && (
          <div className="rounded-xl border border-dashed border-line-strong px-6 py-16 text-center">
            <p className="text-xl font-semibold tracking-tight text-ink">START YOUR INVESTING JOURNEY NOW WITH ZeroRisk</p>
            <Link
              to="/market"
              className="mt-6 inline-block rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
            >
              Browse Market
            </Link>
          </div>
        )}

        {stocks.length > 0 && (
          <>
            <p className="mb-3 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Holdings</p>

            <div className="animate-fade-up overflow-x-auto rounded-xl border border-line bg-surface motion-reduce:animate-none">
              <table className="w-full text-left text-sm">
                <thead className="border-b border-line font-mono text-[11px] tracking-wider text-ink-muted uppercase">
                  <tr>
                    <th scope="col" className="px-5 py-3.5 font-medium">Stock</th>
                    <th scope="col" className="px-5 py-3.5 text-right font-medium">Buy price</th>
                    <th scope="col" className="px-5 py-3.5 text-right font-medium">Current price</th>
                    <th scope="col" className="px-5 py-3.5 text-right font-medium">Quantity</th>
                    <th scope="col" className="px-5 py-3.5 text-right font-medium">P/L</th>
                    <th scope="col" aria-label="Sell" className="px-5 py-3.5"></th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-line">
                  {stocks.map((stock) => {
                    const profitLoss = (stock.price - stock.buyPrice) * stock.quantity;
                    const isSelling = selling === stock.symbol;
                    return (
                      <Fragment key={stock.symbol}>
                        {/* The row turns slightly grey when the mouse is over it. */}
                        <tr className="transition-colors hover:bg-surface-subtle">
                          <td className="px-5 py-4">
                            <p className="font-semibold text-ink">{stock.symbol}</p>
                            <p className="truncate text-xs text-ink-secondary">{stock.name}</p>
                          </td>
                          <td className="px-5 py-4 text-right font-mono whitespace-nowrap text-ink-secondary tabular-nums">{zr(stock.buyPrice)}</td>
                          <td className="px-5 py-4 text-right font-mono whitespace-nowrap text-ink tabular-nums">{zr(stock.price)}</td>
                          <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{stock.quantity}</td>
                          <td className={`px-5 py-4 text-right font-mono font-medium whitespace-nowrap tabular-nums ${profitLossColor(profitLoss)}`}>
                            {zrSigned(profitLoss)}
                          </td>
                          <td className="px-5 py-4 text-right">
                            <button
                              type="button"
                              onClick={() => setSelling(isSelling ? "" : stock.symbol)}
                              aria-expanded={isSelling}
                              aria-label={`Sell ${stock.symbol}`}
                              className="rounded-md border border-bear/30 bg-bear-tint px-4 py-2 text-sm font-semibold whitespace-nowrap text-bear transition-colors hover:bg-bear hover:text-white focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-bear"
                            >
                              Sell Stock
                            </button>
                          </td>
                        </tr>

                        {/* The sell form gets its own row, as wide as the whole table (6 columns). */}
                        {isSelling && (
                          <tr className="bg-surface-subtle">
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
          </>
        )}
      </div>
    </main>
  );
}
