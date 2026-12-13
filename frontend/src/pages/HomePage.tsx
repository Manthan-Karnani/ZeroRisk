import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { inr } from "../lib/money-format";

/**
 * Placeholder rows with made-up prices, the same for every user.
 * Replace with the user's real holdings once the trading backend exists.
 */
const SAMPLE_HOLDINGS = [
  { symbol: "RELIANCE", name: "Reliance Industries", price: 1400, quantity: 10 },
  { symbol: "TCS", name: "Tata Consultancy Services", price: 3200, quantity: 5 },
  { symbol: "INFY", name: "Infosys", price: 1500, quantity: 8 },
];

/** Portfolio, the page users land on after sign-in (/home). Session check comes from RequireLogin; top bar, sidebar and status bar from AppFrame. */
export function HomePage() {
  useDocumentTitle("ZeroRisk | Portfolio");

  const user = useSignedInUser();
  const totalValue = SAMPLE_HOLDINGS.reduce((sum, stock) => sum + stock.price * stock.quantity, 0);

  return (
    <main id="home-main" className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
          <div className="min-w-0">
            <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Portfolio</p>
            <h1 className="text-3xl font-semibold tracking-tight break-words text-ink">{user?.username}</h1>
          </div>

          <div className="sm:text-right">
            <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Total holdings value</p>
            <p className="font-mono text-2xl text-ink tabular-nums">{inr.format(totalValue)}</p>
          </div>
        </div>

        <div className="overflow-x-auto rounded-md border border-line bg-surface">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-line bg-surface-subtle font-mono text-[11px] tracking-wider text-ink-muted uppercase">
              <tr>
                <th scope="col" className="px-5 py-3 font-medium">Stock</th>
                <th scope="col" className="px-5 py-3 text-right font-medium">Current price</th>
                <th scope="col" className="px-5 py-3 text-right font-medium">Quantity</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line">
              {SAMPLE_HOLDINGS.map((stock) => (
                <tr key={stock.symbol}>
                  <td className="px-5 py-4">
                    <p className="font-semibold text-ink">{stock.symbol}</p>
                    <p className="text-ink-secondary">{stock.name}</p>
                  </td>
                  <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{inr.format(stock.price)}</td>
                  <td className="px-5 py-4 text-right font-mono text-ink tabular-nums">{stock.quantity}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </main>
  );
}
