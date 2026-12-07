/*
 * Shared setup for every page behind sign-in (home, news, ...):
 * session check, username in the top bar, sign out, theme switch and status bar.
 */
import { ApiError, currentUser, logout, type AuthUser } from "./api";
import { mountStatusBar } from "./status-bar";
import { mountThemeToggle } from "./theme";

const SIGN_IN_PAGE = "/";

function el<T extends HTMLElement>(id: string): T {
  const node = document.getElementById(id);
  if (!node) throw new Error(`Missing element #${id}`);
  return node as T;
}

function showFatalError(err: unknown): void {
  // Not "signed out" but a broken backend (down, outdated, erroring). Say so instead of
  // bouncing to sign in, which would look like a sign-in loop with no explanation.
  const reason = err instanceof ApiError ? err.message : "Something went wrong.";
  const status = err instanceof ApiError && err.status ? ` (HTTP ${err.status})` : "";
  document.body.innerHTML = "";
  const box = document.createElement("div");
  box.className = "mx-auto mt-24 max-w-md rounded-md border border-bear/30 bg-bear-tint px-4 py-3 text-sm text-bear";
  box.setAttribute("role", "alert");
  box.textContent = `Could not check your sign-in${status}: ${reason} Make sure the backend is running the latest code, then reload.`;
  document.body.append(box);
}

/**
 * Sets up the page and resolves with the signed-in user once confirmed.
 * Resolves with null when there is none (the browser is already on its way to sign in).
 */
export async function mountSignedInPage(): Promise<AuthUser | null> {
  mountThemeToggle(el<HTMLButtonElement>("theme-toggle"));
  mountStatusBar(el<HTMLSpanElement>("ist-clock"), el<HTMLSpanElement>("market-status"), el<HTMLSpanElement>("market-dot"));

  const logoutBtn = el<HTMLButtonElement>("logout-btn");
  logoutBtn.addEventListener("click", async () => {
    logoutBtn.disabled = true;
    try {
      await logout();
    } catch {
      // Even if the call fails, leave the page; the session expires on its own.
    }
    window.location.replace(SIGN_IN_PAGE);
  });

  let user: AuthUser | null;
  try {
    user = await currentUser();
  } catch (err) {
    showFatalError(err);
    return null;
  }
  if (!user) {
    window.location.replace(SIGN_IN_PAGE);
    return null;
  }
  el<HTMLSpanElement>("username").textContent = user.username;
  el<HTMLDivElement>("app").classList.remove("invisible");
  return user;
}
