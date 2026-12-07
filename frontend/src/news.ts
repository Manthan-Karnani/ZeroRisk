import { ApiError, fetchNews, type NewsItem, type NewsResponse } from "./lib/api";
import { mountSignedInPage } from "./lib/signed-in-page";

/** Re-read our backend every 5 minutes while the page is open. This never calls Marketaux. */
const RELOAD_MS = 5 * 60 * 1000;

function el<T extends HTMLElement>(id: string): T {
  const node = document.getElementById(id);
  if (!node) throw new Error(`Missing element #${id}`);
  return node as T;
}

const list = el<HTMLOListElement>("news-list");
const statusLine = el<HTMLParagraphElement>("news-status");
const dateLine = el<HTMLParagraphElement>("news-date");
const updatedLabel = el<HTMLSpanElement>("news-updated");
const marketLabel = el<HTMLParagraphElement>("news-market");

const istTime = new Intl.DateTimeFormat("en-IN", {
  timeZone: "Asia/Kolkata",
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

const istDate = new Intl.DateTimeFormat("en-IN", {
  timeZone: "Asia/Kolkata",
  weekday: "long",
  day: "numeric",
  month: "long",
  year: "numeric",
});

function isWebUrl(url: string | null): url is string {
  return !!url && /^https?:\/\//i.test(url);
}

/** Small helper: an element with classes and (always as plain text) content. */
function make<K extends keyof HTMLElementTagNameMap>(tag: K, className: string, text?: string): HTMLElementTagNameMap[K] {
  const node = document.createElement(tag);
  node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function renderArticle(item: NewsItem): HTMLLIElement {
  const li = make("li", "animate-fade-up");

  // The whole card is a link to the original article, opened in a new tab.
  const card = make(
    "a",
    "group flex gap-5 rounded-lg border border-line bg-surface/60 p-5 transition-colors hover:border-line-strong hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand",
  );
  card.href = item.url;
  card.target = "_blank";
  card.rel = "noopener noreferrer";

  const body = make("div", "min-w-0 flex-1");

  const meta = make("p", "mb-2 flex flex-wrap items-center gap-x-2 font-mono text-[11px] tracking-wider text-ink-muted uppercase");
  meta.append(make("span", "text-ink-secondary", item.source ?? "Unknown source"));
  meta.append(make("span", "", "·"));
  meta.append(make("span", "", `${istTime.format(new Date(item.publishedAt))} IST`));
  if (item.market !== "in") {
    meta.append(make("span", "rounded border border-paper-line bg-paper-tint px-1.5 py-px text-paper", item.market.toUpperCase()));
  }
  body.append(meta);

  body.append(make("h2", "text-base leading-snug font-semibold text-ink group-hover:text-brand", item.title));

  if (item.description) {
    body.append(make("p", "mt-1.5 line-clamp-2 text-sm text-ink-secondary", item.description));
  }

  if (item.symbols.length > 0) {
    const chips = make("div", "mt-3 flex flex-wrap gap-1.5");
    for (const symbol of item.symbols) {
      chips.append(make("span", "rounded border border-line bg-surface-subtle px-1.5 py-0.5 font-mono text-[10px] tracking-wider text-ink-secondary", symbol));
    }
    body.append(chips);
  }

  card.append(body);

  if (isWebUrl(item.imageUrl)) {
    const img = make("img", "hidden h-24 w-36 shrink-0 rounded-md border border-line object-cover sm:block");
    img.src = item.imageUrl;
    img.alt = "";
    img.loading = "lazy";
    img.referrerPolicy = "no-referrer";
    img.addEventListener("error", () => img.remove()); // broken image: just drop it
    card.append(img);
  }

  li.append(card);
  return li;
}

function render(news: NewsResponse): void {
  dateLine.textContent = istDate.format(new Date(`${news.date}T12:00:00+05:30`));
  updatedLabel.textContent = news.updatedAt ? `${istTime.format(new Date(news.updatedAt))} IST` : "--";

  const onlyUs = news.articles.length > 0 && news.articles.every((a) => a.market === "us");
  marketLabel.textContent = onlyUs ? "US market · No Indian news yet today" : "Indian market";

  list.replaceChildren(...news.articles.map(renderArticle));

  if (news.articles.length === 0) {
    statusLine.textContent = "No news yet today. News is collected every hour, so check back soon.";
    statusLine.classList.remove("hidden");
  } else {
    statusLine.classList.add("hidden");
  }
}

async function load(): Promise<void> {
  try {
    render(await fetchNews());
  } catch (err) {
    if (err instanceof ApiError && err.status === 401) {
      window.location.replace("/"); // signed out meanwhile (e.g. in another tab)
      return;
    }
    // Keep whatever is already shown; just say the refresh failed.
    statusLine.textContent = err instanceof ApiError ? err.message : "Could not load the news.";
    statusLine.classList.remove("hidden");
  }
}

void mountSignedInPage().then((user) => {
  if (!user) return;
  void load();
  window.setInterval(() => void load(), RELOAD_MS);
});
