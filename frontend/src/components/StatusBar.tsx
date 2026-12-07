import { useEffect, useState } from "react";
import { readMarketClock } from "../lib/market-clock";

/** Bottom status bar: NSE open / closed and a live IST clock. */
export function StatusBar() {
  const [clock, setClock] = useState(readMarketClock);

  useEffect(() => {
    const timer = window.setInterval(() => setClock(readMarketClock()), 1000);
    return () => window.clearInterval(timer);
  }, []);

  return (
    <footer className="relative z-10 flex flex-wrap items-center justify-end gap-x-6 gap-y-1 border-t border-line bg-canvas/80 px-6 py-2.5 font-mono text-[11px] tracking-wider text-ink-muted uppercase backdrop-blur-sm sm:px-10">
      <span className="flex items-center gap-2">
        NSE
        <span className={`h-1.5 w-1.5 rounded-full ${clock.open ? "bg-bull" : "bg-ink-muted"}`}></span>
        <span className={clock.open ? "text-bull" : "text-ink-secondary"}>{clock.open ? "Open" : "Closed"}</span>
      </span>
      <span>
        IST <span className="text-ink-secondary">{clock.time}</span>
      </span>
      <span>v0.1.0</span>
    </footer>
  );
}
