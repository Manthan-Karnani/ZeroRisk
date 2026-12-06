import { ApiError, login, register, type AuthUser } from "./lib/api";
import { getTheme, toggleTheme } from "./lib/theme";

type Mode = "login" | "register";

const USERNAME_PATTERN = /^[A-Za-z0-9 ._-]+$/;
const SESSION_KEY = "zr-user";

function el<T extends HTMLElement>(id: string): T {
  const node = document.getElementById(id);
  if (!node) throw new Error(`Missing element #${id}`);
  return node as T;
}

const form = el<HTMLFormElement>("auth-form");
const usernameInput = el<HTMLInputElement>("username");
const passwordInput = el<HTMLInputElement>("password");
const confirmInput = el<HTMLInputElement>("confirm-password");
const confirmGroup = el<HTMLDivElement>("confirm-group");
const passwordHint = el<HTMLParagraphElement>("password-hint");
const submitBtn = el<HTMLButtonElement>("submit-btn");
const message = el<HTMLDivElement>("form-message");
const tabLogin = el<HTMLButtonElement>("tab-login");
const tabRegister = el<HTMLButtonElement>("tab-register");
const switchHint = el<HTMLParagraphElement>("switch-hint");
const themeToggle = el<HTMLButtonElement>("theme-toggle");

let mode: Mode = "login";

/* ---------- Theme ---------- */

function syncThemeLabel(): void {
  themeToggle.setAttribute(
    "aria-label",
    getTheme() === "dark" ? "Switch to light mode" : "Switch to dark mode",
  );
}

themeToggle.addEventListener("click", () => {
  toggleTheme();
  syncThemeLabel();
});
syncThemeLabel();

/* ---------- Messages ---------- */

const MESSAGE_STYLES = {
  error: ["border-bear/30", "bg-bear-tint", "text-bear"],
  success: ["border-bull/30", "bg-bull-tint", "text-bull"],
} as const;

function showMessage(kind: keyof typeof MESSAGE_STYLES, text: string): void {
  message.classList.remove("hidden", ...MESSAGE_STYLES.error, ...MESSAGE_STYLES.success);
  message.classList.add(...MESSAGE_STYLES[kind]);
  message.textContent = text;
}

function clearMessage(): void {
  message.classList.add("hidden");
  message.textContent = "";
}

/* ---------- Sign in / Create account switch ---------- */

const ACTIVE_TAB = ["bg-surface-active", "text-ink"];
const INACTIVE_TAB = ["text-ink-secondary", "hover:text-ink"];

function setTabState(tab: HTMLButtonElement, active: boolean): void {
  tab.setAttribute("aria-selected", String(active));
  tab.classList.remove(...ACTIVE_TAB, ...INACTIVE_TAB);
  tab.classList.add(...(active ? ACTIVE_TAB : INACTIVE_TAB));
}

function setMode(next: Mode): void {
  mode = next;
  const isRegister = mode === "register";

  setTabState(tabLogin, !isRegister);
  setTabState(tabRegister, isRegister);

  confirmGroup.classList.toggle("hidden", !isRegister);
  passwordHint.classList.toggle("hidden", !isRegister);
  confirmInput.required = isRegister;
  confirmInput.value = "";
  passwordInput.autocomplete = isRegister ? "new-password" : "current-password";

  submitBtn.textContent = isRegister ? "Create account" : "Sign in";
  switchHint.innerHTML = isRegister
    ? 'Already have an account? <button type="button" id="switch-link" class="font-medium text-brand hover:underline">Sign in</button>'
    : 'New to ZeroRisk? <button type="button" id="switch-link" class="font-medium text-brand hover:underline">Create an account</button>';
  el<HTMLButtonElement>("switch-link").addEventListener("click", () =>
    setMode(isRegister ? "login" : "register"),
  );

  document.title = isRegister ? "ZeroRisk | Create account" : "ZeroRisk | Sign in";
  clearMessage();
}

tabLogin.addEventListener("click", () => setMode("login"));
tabRegister.addEventListener("click", () => setMode("register"));

/* ---------- Show / hide password ---------- */

document.querySelectorAll<HTMLButtonElement>("[data-toggle-password]").forEach((btn) => {
  btn.addEventListener("click", () => {
    const input = el<HTMLInputElement>(btn.dataset.togglePassword ?? "");
    const reveal = input.type === "password";
    input.type = reveal ? "text" : "password";
    btn.textContent = reveal ? "Hide" : "Show";
  });
});

/* ---------- Validation (mirrors the backend rules) ---------- */

function validate(username: string, password: string): string | null {
  if (!username) return "Username is required.";
  if (!password) return "Password is required.";
  if (mode === "login") return null;

  if (username.length < 3 || username.length > 50) {
    return "Username must be between 3 and 50 characters.";
  }
  if (!USERNAME_PATTERN.test(username)) {
    return "Username can only contain letters, numbers, spaces, dots, underscores and hyphens.";
  }
  if (password.length < 8 || password.length > 72) {
    return "Password must be between 8 and 72 characters.";
  }
  if (password !== confirmInput.value) return "Passwords do not match.";
  return null;
}

/* ---------- Submit ---------- */

function setBusy(busy: boolean): void {
  submitBtn.disabled = busy;
  if (busy) {
    submitBtn.textContent = mode === "register" ? "Creating account..." : "Signing in...";
  } else {
    submitBtn.textContent = mode === "register" ? "Create account" : "Sign in";
  }
}

function onSignedIn(user: AuthUser, created: boolean): void {
  // Temporary: remember who is signed in for this browser tab.
  // This will be replaced by proper session tokens when the dashboard is built.
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(user));
  form.reset();
  if (created) setMode("login");
  showMessage(
    "success",
    created
      ? `Account created. Welcome to ZeroRisk, ${user.username}.`
      : `Signed in as ${user.username}.`,
  );
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearMessage();

  const username = usernameInput.value.trim();
  const password = passwordInput.value;

  const error = validate(username, password);
  if (error) {
    showMessage("error", error);
    return;
  }

  setBusy(true);
  try {
    const credentials = { username, password };
    const user = mode === "register" ? await register(credentials) : await login(credentials);
    onSignedIn(user, mode === "register");
  } catch (err) {
    showMessage("error", err instanceof ApiError ? err.message : "Something went wrong. Please try again.");
  } finally {
    setBusy(false);
  }
});

setMode("login");
