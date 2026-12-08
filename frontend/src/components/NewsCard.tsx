import { useState } from "react";
import type { NewsItem } from "../lib/api";
import { istTime, isWebUrl } from "../lib/news-format";

/** One article. The whole card is a link to the original article, opened in a new tab. */
export function NewsCard({ item }: { item: NewsItem }) {
  const [imageBroken, setImageBroken] = useState(false);

  return (
    <li className="animate-fade-up motion-reduce:animate-none">
      <a
        href={item.url}
        target="_blank"
        rel="noopener noreferrer"
        className="group flex gap-5 rounded-lg border border-line bg-surface/60 p-5 transition-colors hover:border-line-strong hover:bg-surface focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
      >
        <div className="min-w-0 flex-1">
          <p className="mb-2 flex flex-wrap items-center gap-x-2 font-mono text-[11px] tracking-wider text-ink-muted uppercase">
            <span className="text-ink-secondary">{item.source ?? "Unknown source"}</span>
            <span>·</span>
            <span>{`${istTime.format(new Date(item.publishedAt))} IST`}</span>
            {item.market !== "in" ? (
              <span className="rounded border border-paper-line bg-paper-tint px-1.5 py-px text-paper">{item.market.toUpperCase()}</span>
            ) : null}
          </p>

          <h2 className="text-base leading-snug font-semibold text-ink group-hover:text-brand">{item.title}</h2>

          {item.description ? <p className="mt-1.5 line-clamp-2 text-sm text-ink-secondary">{item.description}</p> : null}

          {item.symbols.length > 0 ? (
            <div className="mt-3 flex flex-wrap gap-1.5">
              {item.symbols.map((symbol, i) => (
                <span key={`${symbol}-${i}`} className="rounded border border-line bg-surface-subtle px-1.5 py-0.5 font-mono text-[10px] tracking-wider text-ink-secondary">
                  {symbol}
                </span>
              ))}
            </div>
          ) : null}
        </div>

        {isWebUrl(item.imageUrl) && !imageBroken ? (
          <img
            src={item.imageUrl}
            alt=""
            loading="lazy"
            referrerPolicy="no-referrer"
            onError={() => setImageBroken(true)} // broken image: just drop it
            className="hidden h-24 w-36 shrink-0 rounded-md border border-line object-cover sm:block"
          />
        ) : null}
      </a>
    </li>
  );
}
