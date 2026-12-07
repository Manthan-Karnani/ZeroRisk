import { ApiError, currentUser, logout } from "./lib/api";
import { mountStatusBar } from "./lib/status-bar";
import { mountThemeToggle } from "./lib/theme";

const SIGN_IN_PAGE = "/";

function el<T extends HTMLElement>(id: string): T {
  const node = document.getElementById(id);
  if (!node) throw new Error(`Missing element #${id}`);
  return node as T;
}

const app = el<HTMLDivElement>("app");
const usernameLabel = el<HTMLSpanElement>("username");
const logoutBtn = el<HTMLButtonElement>("logout-btn");

mountThemeToggle(el<HTMLButtonElement>("theme-toggle"));
mountStatusBar(el<HTMLSpanElement>("ist-clock"), el<HTMLSpanElement>("market-status"), el<HTMLSpanElement>("market-dot"));

/* ---------- Session guard ---------- */

// The backend decides who is signed in (session cookie). No valid session: back to sign in.
async function guard(): Promise<void> {
  let user;
  try {
    user = await currentUser();
  } catch (err) {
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
    return;
  }
  if (!user) {
    window.location.replace(SIGN_IN_PAGE);
    return;
  }
  usernameLabel.textContent = user.username;
  app.classList.remove("invisible");
}

void guard();

/* ---------- Sign out ---------- */

logoutBtn.addEventListener("click", async () => {
  logoutBtn.disabled = true;
  try {
    await logout();
  } catch {
    // Even if the call fails, leave the page; the session expires on its own.
  }
  window.location.replace(SIGN_IN_PAGE);
});
