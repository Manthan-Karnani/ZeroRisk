import { TOP_COMPANIES } from "./ticker-data";

/**
 * Fills the scrolling ticker banner. The list is rendered twice, side by side;
 * the CSS animation slides the track left by exactly one copy, then loops,
 * so the movement looks endless.
 */
export function mountTicker(track: HTMLElement): void {
  const items = TOP_COMPANIES.map(({ symbol, name }) => {
    const item = document.createElement("span");
    item.className = "ticker-item";
    item.title = name;
    item.textContent = symbol;
    return item;
  });

  const copyA = document.createElement("div");
  copyA.className = "ticker-copy";
  copyA.append(...items);

  const copyB = copyA.cloneNode(true) as HTMLDivElement;
  copyB.setAttribute("aria-hidden", "true");

  track.replaceChildren(copyA, copyB);
}
