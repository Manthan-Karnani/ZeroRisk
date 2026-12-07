/*
 * Shared frame for every page behind sign-in (home, news, ...):
 * session check, username in the top bar, sign out, theme switch, sidebar and status bar.
 * The page itself is drawn in place of <Outlet />.
 */
import { useEffect, useState } from "react";
import { Outlet, useNavigate } from "react-router";
import { ApiError, currentUser, logout, type AuthUser } from "../lib/api";
import { BrandLink } from "./BrandLink";
import { Sidebar } from "./Sidebar";
import { StatusBar } from "./StatusBar";
import { ThemeToggle } from "./ThemeToggle";

const SIGN_IN_PAGE = "/";

type Session = { state: "checking" } | { state: "signed-in"; user: AuthUser } | { state: "failed"; error: unknown };

/**
 * Not "signed out" but a broken backend (down, outdated, erroring). Say so instead of
 * bouncing to sign in, which would look like a sign-in loop with no explanation.
 */
function FatalError({ error }: { error: unknown }) {
  const reason = error instanceof ApiError ? error.message : "Something went wrong.";
  const status = error instanceof ApiError && error.status ? ` (HTTP ${error.status})` : "";
  return (
    <div className="mx-auto mt-24 max-w-md rounded-md border border-bear/30 bg-bear-tint px-4 py-3 text-sm text-bear" role="alert">
      {`Could not check your sign-in${status}: ${reason} Make sure the backend is running the latest code, then reload.`}
    </div>
  );
}

export function SignedInLayout() {
  const navigate = useNavigate();
  const [session, setSession] = useState<Session>({ state: "checking" });
  const [signingOut, setSigningOut] = useState(false);

  // Checked once when a signed-in page is first opened; moving between pages keeps the result.
  useEffect(() => {
    let active = true;
    currentUser().then(
      (user) => {
        if (!active) return;
        if (user) setSession({ state: "signed-in", user });
        else navigate(SIGN_IN_PAGE, { replace: true });
      },
      (error: unknown) => {
        if (active) setSession({ state: "failed", error });
      },
    );
    return () => {
      active = false;
    };
  }, []);

  async function signOut(): Promise<void> {
    setSigningOut(true);
    try {
      await logout();
    } catch {
      // Even if the call fails, leave the page; the session expires on its own.
    }
    navigate(SIGN_IN_PAGE, { replace: true });
  }

  if (session.state === "failed") return <FatalError error={session.error} />;

  const user = session.state === "signed-in" ? session.user : null;

  return (
    // Hidden until the session is confirmed, so a signed-out visitor never sees this page.
    <div className={`relative flex h-dvh flex-col${user ? "" : " invisible"}`}>
      {/* Top bar */}
      <header className="relative z-10 flex items-center justify-between border-b border-line px-6 py-4 sm:px-10">
        <BrandLink to="/home" />

        <div className="flex items-center gap-3">
          <span className="hidden font-mono text-[11px] tracking-wider text-ink-secondary uppercase sm:inline">
            <span className="text-ink-muted">Signed in as</span>{" "}
            <span className="ml-1 text-ink">{user?.username}</span>
          </span>

          <ThemeToggle />

          <button
            type="button"
            onClick={() => void signOut()}
            disabled={signingOut}
            className="inline-flex h-9 items-center gap-2 rounded-md border border-line bg-surface px-3 font-mono text-[11px] tracking-wider text-ink-secondary uppercase transition-colors hover:bg-surface-subtle hover:text-ink focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:opacity-60"
          >
            <svg className="h-3.5 w-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9" />
            </svg>
            Sign out
          </button>
        </div>
      </header>

      <div className="relative z-10 flex min-h-0 flex-1">
        <Sidebar />
        {/* The current page (Home, News, ...). It reads the user with useSignedInUser(). */}
        <Outlet context={user} />
      </div>

      <StatusBar />
    </div>
  );
}
