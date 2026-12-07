import { Link } from "react-router";

/** ZeroRisk logo and name, linking to the given page. */
export function BrandLink({ to }: { to: string }) {
  return (
    <Link to={to} className="flex items-center gap-2.5" aria-label="ZeroRisk home">
      <img src="/brand/logo-128.png" alt="" width="36" height="36" className="h-9 w-9 shrink-0 rounded-lg ring-1 ring-line" />
      <span className="text-lg font-semibold tracking-tight text-ink">
        Zero<span className="text-ink-secondary">Risk</span>
      </span>
    </Link>
  );
}
