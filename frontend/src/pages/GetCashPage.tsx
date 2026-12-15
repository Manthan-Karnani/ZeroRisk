import { useDocumentTitle } from "../hooks/useDocumentTitle";

// 1 rupee buys 1,000 ZR.
const ZR_PER_RUPEE = 1000;

// The packs the user can pick from, in rupees.
const PRICES = [1, 10, 20, 50, 100, 150];

/** Get more dummy cash (/get-cash). Shows one postcard per pack. The buttons do nothing yet. */
export function GetCashPage() {
  useDocumentTitle("ZeroRisk | Get more dummy cash");

  return (
    <main className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        {/* Page heading */}
        <div className="mb-8 border-b border-line pb-6">
          <h1 className="text-3xl font-semibold tracking-tight text-ink">Get more ZeroRisk cash</h1>
        </div>

        {/* One postcard for each price. 1 column on phones, 2 on bigger screens. */}
        <div className="grid gap-6 sm:grid-cols-2">
          {PRICES.map((rupees) => (
            <CashCard key={rupees} rupees={rupees} />
          ))}
        </div>
      </div>
    </main>
  );
}

/** One postcard: the ZR you get on the left, a stamp with the rupee price on the right. */
function CashCard({ rupees }: { rupees: number }) {
  const amount = rupees * ZR_PER_RUPEE; // how much dummy cash this pack gives

  return (
    // Outer card. It lifts up a little when the mouse is over it.
    <div className="rounded-lg border border-paper-line bg-surface p-2 shadow-sm transition-all duration-200 hover:-translate-y-1 hover:shadow-lg">
      {/* Inner dashed frame, like the edge of a postcard. */}
      <div className="flex gap-4 rounded-md border border-dashed border-paper-line bg-paper-tint p-5">
        {/* Left half: what you get, and the button */}
        <div className="flex flex-1 flex-col">
          <p className="font-mono text-[10px] tracking-widest text-paper uppercase">ZeroRisk cash</p>

          <div className="my-6">
            <p className="text-xs text-ink-secondary">You get</p>
            <p className="font-mono text-2xl font-semibold text-ink tabular-nums">ZR {amount.toLocaleString("en-IN")}</p>
          </div>

          {/* Does nothing yet: we only want to see how it looks. */}
          <button
            type="button"
            className="mt-auto rounded-md bg-brand px-4 py-2 text-sm font-semibold text-ink-inverse transition-colors hover:bg-brand-hover"
          >
            Buy for ₹{rupees}
          </button>
        </div>

        {/* Right half: a stamp and address lines, just for looks */}
        <div className="flex w-24 flex-col items-end border-l border-dashed border-paper-line pl-4">
          <div className="w-16 rotate-3 rounded-sm border-2 border-dashed border-paper bg-surface py-3 text-center">
            <p className="font-mono text-lg font-bold text-paper">₹{rupees}</p>
          </div>

          <div className="mt-auto w-full space-y-3">
            <div className="h-px bg-paper-line" />
            <div className="h-px bg-paper-line" />
            <div className="h-px bg-paper-line" />
          </div>
        </div>
      </div>
    </div>
  );
}
