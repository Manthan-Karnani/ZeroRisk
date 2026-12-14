/*
 * Shared frame for every page behind sign-in: top bar (username, balance, theme switch, sign out),
 * sidebar and status bar. Only drawn by RequireLogin, once the user is known.
 * The page itself (Home, News, ...) is drawn in place of <Outlet />.
 */
import { Outlet, useNavigate } from "react-router";
import type { SignedIn } from "../hooks/useSignedInUser";
import { logout } from "../lib/api";
import { inr } from "../lib/money-format";
import { BrandLink } from "./BrandLink";
import { Sidebar } from "./Sidebar";
import { StatusBar } from "./StatusBar";
import { ThemeToggle } from "./ThemeToggle";

export function AppFrame({ user, setBalance }: SignedIn) {
  const navigate = useNavigate();

  async function signOut() {
    try {
      await logout();
    } catch {
      // Ignore: we leave the page anyway.
    }
    navigate("/", { replace: true });
  }

  return (
    <div className="relative flex h-dvh flex-col">
      {/* Top bar */}
      <header className="relative z-10 flex items-center justify-between border-b border-line px-4 py-4 sm:px-10">
        <BrandLink to="/home" />

        <div className="flex items-center gap-2 sm:gap-3">
          <span className="hidden font-mono text-[11px] tracking-wider text-ink-secondary uppercase sm:inline">
            <span className="text-bull">Signed in as</span>
            <span className="ml-1 text-ink">{user.username}</span>
          </span>

          <span className="inline-flex h-9 items-center gap-2 rounded-md border border-ink bg-surface px-3 font-mono text-[11px] tracking-wider whitespace-nowrap">
            <span className="sr-only text-bull uppercase sm:not-sr-only">Balance</span>
            <span className="text-ink tabular-nums">{inr.format(user.balance)}</span>
          </span>

          <ThemeToggle colorClass="border-ink text-ink" />

          <button
            type="button"
            onClick={signOut}
            className="inline-flex h-9 items-center gap-2 rounded-md border border-ink bg-surface px-3 font-mono text-[11px] tracking-wider text-ink uppercase transition-colors hover:bg-surface-subtle focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand"
          >
            <svg className="h-3.5 w-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9" />
            </svg>
            {/* Phones show only the icon, to leave room for the balance. */}
            <span className="sr-only sm:not-sr-only">Sign out</span>
          </button>
        </div>
      </header>

      <div className="relative z-10 flex min-h-0 flex-1">
        <Sidebar />
        {/* The current page (Home, News, ...). It reads the user with useSignedInUser(). */}
        <Outlet context={{ user, setBalance } satisfies SignedIn} />
      </div>

      <StatusBar />
    </div>
  );
}
