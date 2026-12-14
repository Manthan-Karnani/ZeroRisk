/*
 * Guards every page behind sign-in (home, news, ...).
 * Asks the backend who is signed in, then:
 *  - signed in      -> draws AppFrame (top bar, sidebar, status bar) with the page inside
 *  - not signed in  -> goes to the sign-in page
 *  - backend broken -> shows an error (instead of bouncing to sign in with no explanation)
 */
import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { currentUser, type AuthUser } from "../lib/api";
import { AppFrame } from "./AppFrame";

export function RequireLogin() {
  const navigate = useNavigate();
  const [user, setUser] = useState<AuthUser | null>(null); // null = still checking
  const [error, setError] = useState(""); // "" = no error

  // Runs once when the page opens: ask the backend who is signed in.
  useEffect(() => {
    currentUser()
      .then((u) => {
        if (u) setUser(u); // signed in: show the page
        else navigate("/", { replace: true }); // not signed in: go to sign in
      })
      .catch(() => setError("Could not reach the server. Make sure the backend is running, then reload."));
  }, []);

  if (error) return <p className="mx-auto mt-24 max-w-md text-sm text-bear">{error}</p>;
  if (!user) return <p className="mt-24 text-center text-sm text-ink-muted">Loading...</p>;

  return <AppFrame user={user} setBalance={(balance) => setUser({ ...user, balance })} />;
}
