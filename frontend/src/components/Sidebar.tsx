import { NavLink } from "react-router";

// Shared look for every sidebar entry.
const NAV_ITEM_CLASS =
  "flex items-center justify-center gap-3 rounded-md px-3 py-2.5 text-sm font-medium transition-colors md:justify-start " +
  "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand";
const NAV_IDLE_CLASS = "text-ink-secondary hover:bg-surface-subtle hover:text-ink";
// The page the user is on.
const NAV_ACTIVE_CLASS = "bg-brand-tint text-brand";

// React Router tells us which link is the current page (it also sets aria-current="page").
const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `${NAV_ITEM_CLASS} ${isActive ? NAV_ACTIVE_CLASS : NAV_IDLE_CLASS}`;

/** Left sidebar: icons only on small screens, icons + labels from md up. */
export function Sidebar() {
  return (
    <aside className="flex w-14 shrink-0 flex-col border-r border-line bg-surface/60 md:w-56" aria-label="Main navigation">
      <nav className="flex flex-1 flex-col gap-1 overflow-y-auto p-2 md:p-3">
        <p className="mb-2 hidden px-3 pt-2 font-mono text-[10px] tracking-widest text-ink-muted uppercase md:block">Menu</p>

        <NavLink to="/home" title="Portfolio" className={navLinkClass}>
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <rect x="3" y="3" width="7" height="9" rx="1" />
            <rect x="14" y="3" width="7" height="5" rx="1" />
            <rect x="14" y="12" width="7" height="9" rx="1" />
            <rect x="3" y="16" width="7" height="5" rx="1" />
          </svg>
          <span className="hidden md:inline">Portfolio</span>
        </NavLink>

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

        <NavLink to="/get-cash" title="Get more dummy cash" className={navLinkClass}>
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <rect x="2" y="6" width="20" height="12" rx="2" />
            <circle cx="12" cy="12" r="2.5" />
            <path d="M6 12h.01M18 12h.01" />
          </svg>
          <span className="hidden text-left md:inline">Get more ZeroRisk cash</span>
        </NavLink>

        {/* Not working yet: a plain button that does nothing when clicked. */}
        <button type="button" title="Ranking" className={`${NAV_ITEM_CLASS} ${NAV_IDLE_CLASS}`}>
          {/* Podium icon: three blocks of different heights */}
          <svg className="h-4 w-4 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
            <rect x="9" y="5" width="6" height="15" />
            <rect x="3" y="11" width="6" height="9" />
            <rect x="15" y="14" width="6" height="6" />
          </svg>
          <span className="hidden md:inline">Ranking</span>
        </button>
      </nav>
    </aside>
  );
}
