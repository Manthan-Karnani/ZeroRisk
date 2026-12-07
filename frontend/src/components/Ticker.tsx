import { TOP_COMPANIES } from "../lib/ticker-data";

/**
 * Scrolling ticker banner. The list is rendered twice, side by side;
 * the CSS animation slides the track left by exactly one copy, then loops,
 * so the movement looks endless.
 */
export function Ticker() {
  const items = TOP_COMPANIES.map(({ symbol, name }) => (
    <span key={symbol} className="ticker-item" title={name}>
      {symbol}
    </span>
  ));

  return (
    <div className="ticker relative z-10 h-8 border-b border-line bg-surface/80 backdrop-blur-sm" role="marquee" aria-label="Top listed companies in India">
      <div className="ticker-track">
        <div className="ticker-copy">{items}</div>
        <div className="ticker-copy" aria-hidden="true">
          {items}
        </div>
      </div>
    </div>
  );
}
