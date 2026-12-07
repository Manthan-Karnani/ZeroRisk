import { ApiError, currentUser, login, register } from "./lib/api";
import { mountHeroChart } from "./lib/hero-chart";
import { mountStatusBar } from "./lib/status-bar";
import { mountThemeToggle } from "./lib/theme";
import { mountTicker } from "./lib/ticker";

type Mode = "login" | "register";

const USERNAME_PATTERN = /^[A-Za-z0-9 ._-]+$/;
const HOME_PAGE = "/home.html";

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
const submitLabel = el<HTMLSpanElement>("submit-label");
const formTitle = el<HTMLHeadingElement>("form-title");
const formSubtitle = el<HTMLParagraphElement>("form-subtitle");
const switchText = el<HTMLSpanElement>("switch-text");
const switchLink = el<HTMLButtonElement>("switch-link");
const themeToggle = el<HTMLButtonElement>("theme-toggle");

// Already signed in (e.g. coming back later)? Skip the form and go straight home.
currentUser()
  .then((user) => {
    if (user) window.location.replace(HOME_PAGE);
  })
  .catch(() => {
    // Backend unreachable: stay here; the form reports it when used.
  });

let mode: Mode = "login";

/* ---------- Theme ---------- */

mountThemeToggle(themeToggle);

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

const COPY = {
  login: {
    title: "Sign in",
    subtitle: "Welcome back. Pick up where you left off.",
    submit: "Sign in",
    busy: "Signing in...",
    switchText: "New to ZeroRisk?",
    switchLink: "Create an account",
    pageTitle: "ZeroRisk | Sign in",
  },
  register: {
    title: "Create your account",
    subtitle: "Get started with virtual capital in under a minute.",
    submit: "Create account",
    busy: "Creating account...",
    switchText: "Already have an account?",
    switchLink: "Sign in",
    pageTitle: "ZeroRisk | Create account",
  },
} as const;

function setMode(next: Mode): void {
  mode = next;
  const isRegister = mode === "register";
  const copy = COPY[mode];

  formTitle.textContent = copy.title;
  formSubtitle.textContent = copy.subtitle;
  submitLabel.textContent = copy.submit;
  switchText.textContent = copy.switchText;
  switchLink.textContent = copy.switchLink;
  document.title = copy.pageTitle;

  confirmGroup.classList.toggle("hidden", !isRegister);
  passwordHint.classList.toggle("hidden", !isRegister);
  confirmInput.required = isRegister;
  confirmInput.value = "";
  passwordInput.autocomplete = isRegister ? "new-password" : "current-password";

  clearMessage();
}

switchLink.addEventListener("click", () => {
  setMode(mode === "login" ? "register" : "login");
  usernameInput.focus();
});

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
  submitLabel.textContent = busy ? COPY[mode].busy : COPY[mode].submit;
}

function onRegistered(username: string): void {
  form.reset();
  setMode("login");
  usernameInput.value = username;
  showMessage("success", `Account created. Welcome to ZeroRisk, ${username}. Sign in to continue.`);
  passwordInput.focus();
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
    if (mode === "register") {
      const user = await register(credentials);
      onRegistered(user.username);
    } else {
      await login(credentials);
      // The backend has set the session cookie; the home page takes it from here.
      // Stay busy (button disabled) while the next page loads.
      window.location.replace(HOME_PAGE);
      return;
    }
  } catch (err) {
    showMessage("error", err instanceof ApiError ? err.message : "Something went wrong. Please try again.");
  }
  setBusy(false);
});

setMode("login");

/* ---------- Ticker, hero chart and status bar ---------- */

mountTicker(el<HTMLDivElement>("ticker-track"));
mountHeroChart(el<HTMLDivElement>("hero-chart"));
mountStatusBar(el<HTMLSpanElement>("ist-clock"), el<HTMLSpanElement>("market-status"), el<HTMLSpanElement>("market-dot"));
