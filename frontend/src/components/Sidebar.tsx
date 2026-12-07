import { NavLink } from "react-router";

// NavLink marks the current page with aria-current="page"; main.css gives that the brand tint.
// A function (not a plain string) keeps React Router from adding its own "active" class.
const navLinkClass = () => "nav-link";

/** Left sidebar: icons only on small screens, icons + labels from md up. */
export function Sidebar() {
  return (
    <aside className="flex w-14 shrink-0 flex-col border-r border-line bg-surface/60 md:w-56" aria-label="Main navigation">
      <nav className="flex flex-1 flex-col gap-1 overflow-y-auto p-2 md:p-3">
        <p className="mb-2 hidden px-3 pt-2 font-mono text-[10px] tracking-widest text-ink-muted uppercase md:block">Menu</p>

        <NavLink to="/home" title="Dashboard" className={navLinkClass}>
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <rect x="3" y="3" width="7" height="9" rx="1" />
            <rect x="14" y="3" width="7" height="5" rx="1" />
            <rect x="14" y="12" width="7" height="9" rx="1" />
            <rect x="3" y="16" width="7" height="5" rx="1" />
          </svg>
          <span className="hidden md:inline">Dashboard</span>
        </NavLink>

        {/* Market page: not built yet. */}
        <NavLink to="/market" title="Market" className={navLinkClass}>
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <path d="M3 3v18h18" />
            <path d="M7 14l4-4 4 4 5-6" />
          </svg>
          <span className="hidden md:inline">Market</span>
        </NavLink>

        <NavLink to="/news" title="News" className={navLinkClass}>
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <path d="M4 4h13v16H6a2 2 0 0 1-2-2V4z" />
            <path d="M17 8h3v10a2 2 0 0 1-2 2h-1" />
            <path d="M8 8h5M8 12h5M8 16h3" />
          </svg>
          <span className="hidden md:inline">News</span>
        </NavLink>
      </nav>

      {/* Profile: pinned to the bottom of the sidebar. Placeholder, not functional yet. */}
      <div className="border-t border-line p-2 md:p-3">
        <button type="button" title="Profile" className="nav-link w-full md:gap-2.5">
          <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full border border-line-strong bg-surface-subtle md:-ml-0.5" aria-hidden="true">
            <svg className="h-3 w-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.25" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="8" r="4" />
              <path d="M4 21a8 8 0 0 1 16 0" />
            </svg>
          </span>
          <span className="hidden md:inline">Profile</span>
        </button>
      </div>
    </aside>
  );
}
