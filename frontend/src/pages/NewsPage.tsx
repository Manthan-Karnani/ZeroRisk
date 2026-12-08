import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { NewsCard } from "../components/NewsCard";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { useSignedInUser } from "../hooks/useSignedInUser";
import { ApiError, fetchNews, type NewsResponse } from "../lib/api";
import { istDate, istTime } from "../lib/news-format";

/** Re-read our backend every 5 minutes while the page is open. This never calls Marketaux. */
const RELOAD_MS = 5 * 60 * 1000;

const NO_NEWS = "No news yet today. News is collected every hour, so check back soon.";

export function NewsPage() {
  useDocumentTitle("ZeroRisk | News");
  const user = useSignedInUser();
  const navigate = useNavigate();
  const [news, setNews] = useState<NewsResponse | null>(null);
  /** The line above the list; null hides it. */
  const [status, setStatus] = useState<string | null>("Loading news...");

  // Start loading once the session is confirmed, then refresh on a timer.
  useEffect(() => {
    if (!user) return;
    let active = true;

    async function load(): Promise<void> {
      try {
        const next = await fetchNews();
        if (!active) return;
        setNews(next);
        setStatus(next.articles.length === 0 ? NO_NEWS : null);
      } catch (err) {
        if (!active) return;
        if (err instanceof ApiError && err.status === 401) {
          navigate("/", { replace: true }); // signed out meanwhile (e.g. in another tab)
          return;
        }
        // Keep whatever is already shown; just say the refresh failed.
        setStatus(err instanceof ApiError ? err.message : "Could not load the news.");
      }
    }

    void load();
    const timer = window.setInterval(() => void load(), RELOAD_MS);
    return () => {
      active = false;
      window.clearInterval(timer);
    };
  }, [user]);

  const articles = news?.articles ?? [];
  const onlyUs = articles.length > 0 && articles.every((a) => a.market === "us");

  return (
    <main className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        <div className="animate-fade-up mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6 motion-reduce:animate-none">
          <div>
            <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">
              {onlyUs ? "US market · No Indian news yet today" : "Indian market"}
            </p>
            <h1 className="text-3xl font-semibold tracking-tight text-ink">Today's News</h1>
            <p className="mt-1 text-sm text-ink-secondary">{news ? istDate.format(new Date(`${news.date}T12:00:00+05:30`)) : ""}</p>
          </div>
          <p className="font-mono text-[11px] tracking-wider text-ink-muted uppercase">
            Updated <span className="text-ink-secondary">{news?.updatedAt ? `${istTime.format(new Date(news.updatedAt))} IST` : "--"}</span>
          </p>
        </div>

        <p className={`text-sm text-ink-secondary${status === null ? " hidden" : ""}`} role="status">
          {status}
        </p>
        <ol className="space-y-3">
          {articles.map((item, i) => (
            <NewsCard key={`${item.url}-${i}`} item={item} />
          ))}
        </ol>

        <p className="mt-10 font-mono text-[10px] tracking-widest text-ink-muted uppercase">
          News data by Marketaux &middot; Refreshed hourly &middot; Cleared at midnight IST
        </p>
      </div>
    </main>
  );
}
