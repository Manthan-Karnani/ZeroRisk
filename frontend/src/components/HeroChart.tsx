import { useEffect, useRef } from "react";
import { mountHeroChart } from "../lib/hero-chart";

/** Decorative simulated price chart on the sign-in page (drawn by lib/hero-chart.ts). */
export function HeroChart() {
  const container = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!container.current) return;
    return mountHeroChart(container.current);
  }, []);

  return <div ref={container} className="absolute inset-0" aria-hidden="true"></div>;
}
