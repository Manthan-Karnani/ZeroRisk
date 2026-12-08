import { TOP_COMPANIES } from "../lib/ticker-data";

// One name on the tape, followed by a small dot. Dots alternate green / red (market colors).
const ITEM_CLASS =
  "inline-flex cursor-default items-center px-5 font-mono text-[11px] font-medium tracking-[0.08em] whitespace-nowrap text-ink-secondary transition-colors hover:text-ink " +
  "after:ml-10 after:size-[5px] after:rounded-full after:bg-bull even:after:bg-bear";

/**
 * Scrolling ticker banner. The list is rendered twice, side by side;
 * the animation slides the track left by exactly one copy, then loops,
 * so the movement looks endless.
 */
export function Ticker() {
  const items = TOP_COMPANIES.map(({ symbol, name }) => (
    <span key={symbol} className={ITEM_CLASS} title={name}>
      {symbol}
    </span>
  ));

  return (
    // mask-x: soft fade at both ends, like an exchange display board.
    <div
      className="group relative z-10 h-8 overflow-hidden border-b border-line bg-surface/80 mask-x-from-92% backdrop-blur-sm"
      role="marquee"
      aria-label="Top listed companies in India"
    >
      {/* GPU hints keep the movement gliding instead of stepping pixel by pixel. Hovering pauses the tape so a name can be read. */}
      <div className="flex h-full w-max transform-gpu animate-ticker backface-hidden will-change-transform group-hover:[animation-play-state:paused] motion-reduce:animate-none">
        <div className="flex items-center">{items}</div>
        <div className="flex items-center" aria-hidden="true">
          {items}
        </div>
      </div>
    </div>
  );
}
