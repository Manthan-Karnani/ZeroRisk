/*
 * Decorative, simulated price chart for the login page hero.
 * It is NOT real market data: prices come from a seeded random walk.
 * Colors are read from the palette CSS variables, so it follows light/dark mode.
 */

const POINTS = 200;
const AXIS_WIDTH = 84; // space on the right for the price axis
const TICK_MS = 1600;
const EXTREME_WINDOW = 16; // a point is a buy/sell marker if it is the min/max of +-16 neighbours

const inr = new Intl.NumberFormat("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

/** Small deterministic PRNG so the chart looks the same on every load. */
function mulberry32(seed: number): () => number {
  let a = seed;
  return () => {
    a |= 0;
    a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

class PriceWalk {
  private readonly rand: () => number;
  private velocity = 0;

  constructor(seed: number, private price: number) {
    this.rand = mulberry32(seed);
  }

  next(): number {
    // Momentum + noise with a slight upward drift: gives realistic-looking swings.
    this.velocity = this.velocity * 0.55 + (this.rand() - 0.47) * 14;
    this.price = Math.max(100, this.price + this.velocity);
    return this.price;
  }
}

interface Marker {
  index: number;
  kind: "buy" | "sell";
}

function findMarkers(data: number[]): Marker[] {
  const markers: Marker[] = [];
  for (let i = EXTREME_WINDOW; i < data.length - EXTREME_WINDOW; i++) {
    const window = data.slice(i - EXTREME_WINDOW, i + EXTREME_WINDOW + 1);
    if (data[i] === Math.min(...window)) markers.push({ index: i, kind: "buy" });
    else if (data[i] === Math.max(...window)) markers.push({ index: i, kind: "sell" });
  }
  return markers;
}

/** Round grid levels to a "nice" step (10, 20, 25, 50, 100, ...). */
function gridLevels(min: number, max: number, count: number): number[] {
  const raw = (max - min) / count;
  const magnitude = 10 ** Math.floor(Math.log10(raw));
  const step = [1, 2, 2.5, 5, 10].map((m) => m * magnitude).find((s) => s >= raw) ?? raw;
  const levels: number[] = [];
  for (let v = Math.ceil(min / step) * step; v <= max; v += step) levels.push(v);
  return levels;
}

/** Draws the chart into the container. Returns a function that stops it (timers and resize watching). */
export function mountHeroChart(container: HTMLElement): () => void {
  const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const walk = new PriceWalk(20261206, 2400);
  const data = Array.from({ length: POINTS }, () => walk.next());
  const openPrice = data[0];
  let firstRender = true;

  function render(): void {
    const width = container.clientWidth;
    const height = container.clientHeight;
    if (width === 0 || height === 0) return;

    const plotW = width - AXIS_WIDTH;
    const top = 28;
    const bottom = height - 16;

    const lo = Math.min(...data);
    const hi = Math.max(...data);
    const pad = (hi - lo) * 0.12;
    const yMin = lo - pad;
    const yMax = hi + pad;

    const x = (i: number) => (i / (data.length - 1)) * plotW;
    const y = (v: number) => bottom - ((v - yMin) / (yMax - yMin)) * (bottom - top);

    const line = data.map((v, i) => `${i === 0 ? "M" : "L"}${x(i).toFixed(1)},${y(v).toFixed(1)}`).join("");
    const area = `${line}L${plotW},${height}L0,${height}Z`;

    const last = data[data.length - 1];
    const lastX = x(data.length - 1);
    const lastY = y(last);
    const up = last >= openPrice;
    const trend = up ? "var(--market-bull)" : "var(--market-bear)";

    const grid = gridLevels(yMin, yMax, 5)
      .map((v) => {
        const gy = y(v).toFixed(1);
        return `
          <line x1="0" x2="${plotW}" y1="${gy}" y2="${gy}" stroke="var(--border-subtle)" stroke-width="1" />
          <text x="${width - 12}" y="${gy}" dy="3" text-anchor="end" class="font-mono" font-size="10" fill="var(--text-muted)">${inr.format(v)}</text>`;
      })
      .join("");

    const markers = findMarkers(data)
      .map(({ index, kind }) => {
        const mx = x(index);
        const my = y(data[index]);
        const color = kind === "buy" ? "var(--market-bull)" : "var(--market-bear)";
        const labelY = kind === "buy" ? my + 22 : my - 14;
        return `
          <rect x="${(mx - 3).toFixed(1)}" y="${(kind === "buy" ? my + 6 : my - 12).toFixed(1)}" width="6" height="6" fill="${color}" />
          <text x="${mx.toFixed(1)}" y="${labelY.toFixed(1)}" text-anchor="middle" class="font-mono" font-size="10" fill="${color}">
            ${kind === "buy" ? "BUY" : "SELL"} ${inr.format(data[index])}
          </text>`;
      })
      .join("");

    const animateIn = firstRender && !reduceMotion;
    const lineStyle = animateIn
      ? 'style="stroke-dasharray:var(--len);stroke-dashoffset:var(--len);animation:chart-draw 2.2s cubic-bezier(0.4,0,0.2,1) forwards"'
      : "";
    const lateFade = animateIn ? 'style="animation:fade-up 0.6s ease-out 1.9s both"' : "";
    const areaFade = animateIn ? 'style="animation:fade-up 1.2s ease-out 0.6s both"' : "";

    container.innerHTML = `
      <svg width="${width}" height="${height}" viewBox="0 0 ${width} ${height}" xmlns="http://www.w3.org/2000/svg">
        <defs>
          <linearGradient id="hero-area" x1="0" x2="0" y1="0" y2="1">
            <stop offset="0%" stop-color="var(--brand-primary)" stop-opacity="0.22" />
            <stop offset="100%" stop-color="var(--brand-primary)" stop-opacity="0" />
          </linearGradient>
          <linearGradient id="hero-fade-left" x1="0" x2="1" y1="0" y2="0">
            <stop offset="0%" stop-color="var(--bg-canvas)" stop-opacity="1" />
            <stop offset="18%" stop-color="var(--bg-canvas)" stop-opacity="0" />
          </linearGradient>
        </defs>

        <g>${grid}</g>
        <path d="${area}" fill="url(#hero-area)" ${areaFade} />
        <path id="hero-line" d="${line}" fill="none" stroke="var(--brand-primary)" stroke-width="1.75" stroke-linejoin="round" ${lineStyle} />
        <rect x="0" y="0" width="${plotW}" height="${height}" fill="url(#hero-fade-left)" />

        <g ${lateFade}>
          ${markers}
          <line x1="0" x2="${plotW}" y1="${lastY.toFixed(1)}" y2="${lastY.toFixed(1)}" stroke="var(--chart-crosshair)" stroke-width="1" stroke-dasharray="3 4" opacity="0.6" />
          <circle cx="${lastX.toFixed(1)}" cy="${lastY.toFixed(1)}" r="3.5" fill="${trend}">
            ${reduceMotion ? "" : '<animate attributeName="r" values="3.5;4.5;3.5" dur="1.6s" repeatCount="indefinite" />'}
          </circle>
          ${
            reduceMotion
              ? ""
              : `<circle cx="${lastX.toFixed(1)}" cy="${lastY.toFixed(1)}" r="4" fill="none" stroke="${trend}" stroke-width="1.5">
                   <animate attributeName="r" values="4;14" dur="1.6s" repeatCount="indefinite" />
                   <animate attributeName="opacity" values="0.7;0" dur="1.6s" repeatCount="indefinite" />
                 </circle>`
          }
          <rect x="${plotW + 6}" y="${(lastY - 10).toFixed(1)}" width="${AXIS_WIDTH - 12}" height="20" rx="3" fill="${trend}" />
          <text x="${plotW + AXIS_WIDTH / 2}" y="${lastY.toFixed(1)}" dy="3.5" text-anchor="middle" class="font-mono" font-size="10.5" font-weight="600" fill="var(--text-inverse)">${inr.format(last)}</text>
        </g>
      </svg>`;

    if (animateIn) {
      const path = container.querySelector<SVGPathElement>("#hero-line");
      if (path) path.style.setProperty("--len", String(Math.ceil(path.getTotalLength())));
    }
    firstRender = false;
  }

  render();
  const resizeObserver = new ResizeObserver(() => render());
  resizeObserver.observe(container);

  let startTimer: number | undefined;
  let tickTimer: number | undefined;
  if (!reduceMotion) {
    // Start "live" ticks once the draw-in animation is done.
    startTimer = window.setTimeout(() => {
      tickTimer = window.setInterval(() => {
        if (document.hidden) return;
        data.push(walk.next());
        data.shift();
        render();
      }, TICK_MS);
    }, 2600);
  }

  return () => {
    resizeObserver.disconnect();
    window.clearTimeout(startTimer);
    window.clearInterval(tickTimer);
  };
}
