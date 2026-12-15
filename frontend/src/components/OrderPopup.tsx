/** Where an order is right now. "idle" = no order, the popup is hidden. */
export type OrderStatus = "idle" | "processing" | "placed" | "failed";

interface Props {
  status: OrderStatus;
  /** Title when the order went through. Different for buying and selling. */
  successTitle: string;
  /** One line under the title, for example "Bought 3 TCS at ZR 2,614.50 each." */
  message: string;
  onClose: () => void;
}

/** Window over the page: a loading bar while the order is processed, then the result. */
export function OrderPopup({ status, successTitle, message, onClose }: Props) {
  if (status === "idle") return null;

  const titles = { processing: "Processing request", placed: successTitle, failed: "Order failed" };

  return (
    <dialog
      // showModal() puts the window above the page and blocks clicks on everything behind it.
      ref={(dialog) => dialog?.showModal()}
      aria-label={titles[status]}
      // The Escape key closes the window, but not while the order is being processed.
      onCancel={(event) => status === "processing" && event.preventDefault()}
      onClose={() => status !== "processing" && onClose()}
      className="m-auto w-80 rounded-xl border border-line-strong bg-surface p-8 text-center shadow-2xl outline-none backdrop:bg-black/60 backdrop:backdrop-blur-sm"
    >
      {/* The key makes React redraw this part when the status changes, so the fade-up plays again. */}
      <div key={status} className="animate-fade-up motion-reduce:animate-none">
        <div className="flex h-16 items-center justify-center">
          {status === "processing" && <MovingCandles />}
          {status === "placed" && <ResultIcon colors="bg-bull-tint text-bull" path="M5 13l4.5 4.5L19 7" />}
          {status === "failed" && <ResultIcon colors="bg-bear-tint text-bear" path="M6 6l12 12M18 6L6 18" />}
        </div>

        <div role="status">
          <h2 className="mt-5 text-lg font-semibold text-ink">{titles[status]}</h2>
          <p className="mt-1 text-sm text-balance text-ink-secondary">{message}</p>
        </div>

        {status === "processing" ? (
          <div className="mt-6 h-1.5 overflow-hidden rounded-full bg-surface-active">
            <div className="h-full origin-left animate-loading-bar rounded-full bg-brand" />
          </div>
        ) : (
          <button
            type="button"
            autoFocus
            onClick={onClose}
            className="mt-6 w-full rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
          >
            {status === "placed" ? "Done" : "Close"}
          </button>
        )}
      </div>
    </dialog>
  );
}

/** Five green and red bars going up and down, like candles on a stock chart. */
function MovingCandles() {
  const colors = ["bg-bull", "bg-bear", "bg-bull", "bg-bear", "bg-bull"];
  return (
    <div className="flex h-12 items-center gap-2" aria-hidden="true">
      {colors.map((color, i) => (
        // Each bar starts a little later than the one before it, which makes the wave.
        <span
          key={i}
          style={{ animationDelay: `${i * 0.12}s` }}
          className={`h-full w-2 animate-candle rounded-sm motion-reduce:animate-none ${color}`}
        />
      ))}
    </div>
  );
}

/** A tick or a cross in a coloured circle. The line draws itself. */
function ResultIcon({ colors, path }: { colors: string; path: string }) {
  return (
    <span className={`flex h-16 w-16 items-center justify-center rounded-full ${colors}`} aria-hidden="true">
      <svg className="h-8 w-8" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
        <path d={path} pathLength="1" className="animate-[chart-draw_0.5s_ease-out_0.2s_forwards] [stroke-dasharray:1] [stroke-dashoffset:1]" />
      </svg>
    </span>
  );
}
