import { useState } from "react";
import { NewsCard } from "../components/NewsCard";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { fetchNews, type NewsItem } from "../lib/api";

export function NewsPage() {
  useDocumentTitle("ZeroRisk | News");

  const [articles, setArticles] = useState<NewsItem[]>([]); // the news shown on the page
  const [loading, setLoading] = useState(false); // true while we wait for the reply
  const [message, setMessage] = useState("Click the button to get the latest news.");

  // Runs only when the button is clicked. Each click uses one Marketaux call.
  async function getNews() {
    setLoading(true);
    setMessage("");

    try {
      const news = await fetchNews();
      setArticles(news);
      if (news.length === 0) setMessage("No news found right now.");
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "Could not load the news.");
    }

    setLoading(false);
  }

  return (
    <main className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12">
      <div className="mx-auto max-w-4xl">
        <div className="mb-8 flex flex-wrap items-end justify-between gap-4 border-b border-line pb-6">
          <div>
            <p className="mb-2 font-mono text-[11px] tracking-widest text-ink-muted uppercase">Indian market</p>
            <h1 className="text-3xl font-semibold tracking-tight text-ink">Latest News</h1>
          </div>

          {/* Disabled while loading, so a double click does not use two calls. */}
          <button
            type="button"
            onClick={getNews}
            disabled={loading}
            className="rounded-md bg-brand px-4 py-2.5 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:opacity-60"
          >
            {loading ? "Loading..." : "Get news"}
          </button>
        </div>

        <p className="mb-4 text-sm text-ink-secondary" role="status">
          {message}
        </p>

        <ol className="space-y-3">
          {articles.map((item) => (
            <NewsCard key={item.url} item={item} />
          ))}
        </ol>

        <p className="mt-10 font-mono text-[10px] tracking-widest text-ink-muted uppercase">News data by Marketaux</p>
      </div>
    </main>
  );
}
