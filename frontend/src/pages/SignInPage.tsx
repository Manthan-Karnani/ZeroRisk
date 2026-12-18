import { useEffect, useRef, useState, type FormEvent } from "react";
import { useNavigate } from "react-router";
import { BrandLink } from "../components/BrandLink";
import { HeroChart } from "../components/HeroChart";
import { SignInGuide } from "../components/SignInGuide";
import { StatusBar } from "../components/StatusBar";
import { ThemeToggle } from "../components/ThemeToggle";
import { Ticker } from "../components/Ticker";
import { useDocumentTitle } from "../hooks/useDocumentTitle";
import { ApiError, currentUser, login, register } from "../lib/api";

type Mode = "login" | "register";
type Message = { kind: "error" | "success"; text: string };

const USERNAME_PATTERN = /^[A-Za-z0-9 ._-]+$/;
const HOME_PAGE = "/home";

const MESSAGE_STYLES = {
  error: "border-bear/30 bg-bear-tint text-bear",
  success: "border-bull/30 bg-bull-tint text-bull",
} as const;

/* ---------- Sign in / Create account copy ---------- */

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

/* ---------- Validation (mirrors the backend rules) ---------- */

function validate(mode: Mode, username: string, password: string, confirm: string): string | null {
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
  if (password !== confirm) return "Passwords do not match.";
  return null;
}

const INPUT_CLASS =
  "block w-full rounded-md border border-line-strong bg-surface-subtle text-sm text-ink transition-colors placeholder:text-ink-muted focus:border-brand focus:ring-1 focus:ring-brand focus:outline-none";
// Login backdrop: fine dot grid with wider hairline columns, like a trading terminal canvas,
// faded out toward the edges so it does not compete with the content.
const BACKDROP_CLASS =
  "[background-image:radial-gradient(circle_at_1px_1px,var(--border-subtle)_1px,transparent_0),linear-gradient(to_right,var(--border-subtle)_1px,transparent_1px),linear-gradient(to_bottom,var(--border-subtle)_1px,transparent_1px)] " +
  "[background-size:24px_24px,192px_192px,192px_192px] [background-position:0_0,-1px_0,0_-1px] " +
  "[mask-image:radial-gradient(ellipse_80%_70%_at_40%_55%,#000_30%,transparent_100%)]";

const LABEL_CLASS = "mb-1.5 block font-mono text-[11px] tracking-wider text-ink-secondary uppercase";
const SHOW_BUTTON_CLASS = "absolute inset-y-0 right-0 px-3.5 font-mono text-[11px] tracking-wider text-ink-secondary uppercase hover:text-ink";

export function SignInPage() {
  const navigate = useNavigate();
  const [mode, setModeState] = useState<Mode>("login");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [message, setMessage] = useState<Message | null>(null);
  const [busy, setBusy] = useState(false);
  const usernameInput = useRef<HTMLInputElement>(null);
  const passwordInput = useRef<HTMLInputElement>(null);

  const isRegister = mode === "register";
  const copy = COPY[mode];
  useDocumentTitle(copy.pageTitle);

  // Already signed in (e.g. coming back later)? Skip the form and go straight home.
  useEffect(() => {
    let active = true;
    currentUser()
      .then((user) => {
        if (active && user) navigate(HOME_PAGE, { replace: true });
      })
      .catch(() => {
        // Backend unreachable: stay here; the form reports it when used.
      });
    return () => {
      active = false;
    };
  }, []);

  function setMode(next: Mode): void {
    setModeState(next);
    setConfirm("");
    setMessage(null);
  }

  function onSwitch(): void {
    setMode(isRegister ? "login" : "register");
    usernameInput.current?.focus();
  }

  function onRegistered(name: string): void {
    // Clear the form, switch to sign in and fill in the new username.
    setMode("login");
    setPassword("");
    setUsername(name);
    setMessage({ kind: "success", text: `Account created. Welcome to ZeroRisk, ${name}. Sign in to continue.` });
    passwordInput.current?.focus();
  }

  async function onSubmit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault();
    setMessage(null);

    const name = username.trim();
    const error = validate(mode, name, password, confirm);
    if (error) {
      setMessage({ kind: "error", text: error });
      return;
    }

    setBusy(true);
    try {
      const credentials = { username: name, password };
      if (mode === "register") {
        const user = await register(credentials);
        onRegistered(user.username);
      } else {
        await login(credentials);
        // The backend has set the session cookie; the home page takes it from here.
        // Stay busy (button disabled) while the next page opens.
        navigate(HOME_PAGE, { replace: true });
        return;
      }
    } catch (err) {
      setMessage({ kind: "error", text: err instanceof ApiError ? err.message : "Something went wrong. Please try again." });
    }
    setBusy(false);
  }

  return (
    <div className="relative flex min-h-screen flex-col">
      {/* First screen: ticker, top bar, hero and form fill the window; the guide follows below. */}
      <div className="relative flex min-h-svh flex-col">
        {/* Backdrop: first screen only, the guide below stays plain */}
        <div className={`pointer-events-none absolute inset-0 ${BACKDROP_CLASS}`} aria-hidden="true"></div>

        {/* Ticker banner: India's largest listed companies (names only) */}
        <Ticker />

        {/* Top bar */}
        <header className="relative z-10 flex items-center justify-between px-6 py-5 sm:px-10">
          <BrandLink to="/" />
          <ThemeToggle />
        </header>

        <main className="relative z-10 grid flex-1 grid-cols-1 lg:grid-cols-[minmax(0,1fr)_440px] xl:grid-cols-[minmax(0,1fr)_480px]">
          {/* Left: hero + chart */}
          <section className="relative hidden flex-col lg:flex">
            <div className="animate-fade-up px-10 pt-16 pb-10 xl:px-20 xl:pt-24 motion-reduce:animate-none">
              <p className="mb-5 font-mono text-xs tracking-widest text-ink-muted uppercase">NSE &middot; BSE &middot; Equity</p>
              <h1 className="max-w-2xl text-6xl leading-[1.02] font-semibold tracking-tight text-ink xl:text-7xl">
                Learn the market.
                <br />
                <span className="text-ink-secondary">Risk nothing.</span>
              </h1>
              <p className="mt-6 max-w-xl text-lg text-ink-secondary">
                Build and test your strategies on Indian equities with virtual capital. Every lesson the market teaches, none of the losses.
              </p>
            </div>

            {/* Chart (drawn by src/lib/hero-chart.ts) */}
            <div className="relative mt-auto h-[46vh] min-h-72 w-full">
              <HeroChart />
              <span className="absolute top-0 left-10 font-mono text-[10px] tracking-widest text-ink-muted uppercase xl:left-20">Simulated price feed</span>
            </div>
          </section>

          {/* Right: auth card */}
          <section className="flex items-start justify-center px-4 pt-6 pb-16 sm:px-8 lg:items-center lg:pt-0 lg:pr-10 lg:pl-0 xl:pr-16">
            <div className="w-full max-w-sm lg:max-w-none">
              {/* Mobile-only heading (the hero is hidden on small screens) */}
              <div className="mb-8 lg:hidden">
                <h1 className="text-4xl leading-tight font-semibold tracking-tight text-ink">
                  Learn the market.
                  <br />
                  <span className="text-ink-secondary">Risk nothing.</span>
                </h1>
              </div>

              <div className="animate-fade-up rounded-xl border border-line bg-surface/90 p-7 backdrop-blur-sm [animation-delay:120ms] sm:p-8 motion-reduce:animate-none">
                <div className="mb-7">
                  <h2 className="text-xl font-semibold tracking-tight text-ink">{copy.title}</h2>
                  <p className="mt-1 text-sm text-ink-secondary">{copy.subtitle}</p>
                </div>

                <form className="space-y-4" noValidate onSubmit={(event) => void onSubmit(event)}>
                  <div>
                    <label htmlFor="username" className={LABEL_CLASS}>
                      Username
                    </label>
                    <input
                      ref={usernameInput}
                      id="username"
                      name="username"
                      type="text"
                      autoComplete="username"
                      required
                      maxLength={50}
                      value={username}
                      onChange={(event) => setUsername(event.target.value)}
                      className={`${INPUT_CLASS} px-3.5 py-2.5`}
                      placeholder="Your name"
                    />
                  </div>

                  <div>
                    <label htmlFor="password" className={LABEL_CLASS}>
                      Password
                    </label>
                    <div className="relative">
                      <input
                        ref={passwordInput}
                        id="password"
                        name="password"
                        type={showPassword ? "text" : "password"}
                        autoComplete={isRegister ? "new-password" : "current-password"}
                        required
                        maxLength={72}
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                        className={`${INPUT_CLASS} py-2.5 pr-16 pl-3.5`}
                        placeholder="Password"
                      />
                      <button type="button" onClick={() => setShowPassword(!showPassword)} className={SHOW_BUTTON_CLASS}>
                        {showPassword ? "Hide" : "Show"}
                      </button>
                    </div>
                    <p className={`mt-1.5 text-xs text-ink-muted${isRegister ? "" : " hidden"}`}>At least 8 characters.</p>
                  </div>

                  <div className={isRegister ? undefined : "hidden"}>
                    <label htmlFor="confirm-password" className={LABEL_CLASS}>
                      Confirm password
                    </label>
                    <div className="relative">
                      <input
                        id="confirm-password"
                        name="confirm-password"
                        type={showConfirm ? "text" : "password"}
                        autoComplete="new-password"
                        required={isRegister}
                        maxLength={72}
                        value={confirm}
                        onChange={(event) => setConfirm(event.target.value)}
                        className={`${INPUT_CLASS} py-2.5 pr-16 pl-3.5`}
                        placeholder="Repeat password"
                      />
                      <button type="button" onClick={() => setShowConfirm(!showConfirm)} className={SHOW_BUTTON_CLASS}>
                        {showConfirm ? "Hide" : "Show"}
                      </button>
                    </div>
                  </div>

                  <div className={`rounded-md border px-3.5 py-2.5 text-sm ${message ? MESSAGE_STYLES[message.kind] : "hidden"}`} role="alert">
                    {message?.text}
                  </div>

                  <button
                    type="submit"
                    disabled={busy}
                    className="group mt-2 flex w-full items-center justify-center gap-2 rounded-md bg-brand px-4 py-3 text-sm font-medium text-ink-inverse transition-colors hover:bg-brand-hover focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand disabled:cursor-not-allowed disabled:opacity-60"
                  >
                    <span>{busy ? copy.busy : copy.submit}</span>
                    <svg className="h-4 w-4 transition-transform group-hover:translate-x-0.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                      <path d="M5 12h14M13 6l6 6-6 6" />
                    </svg>
                  </button>
                </form>

                <div className="mt-7 border-t border-line pt-5 text-center text-sm text-ink-secondary">
                  <span>{copy.switchText}</span>{" "}
                  <button type="button" onClick={onSwitch} className="ml-1 font-medium text-brand hover:underline">
                    {copy.switchLink}
                  </button>
                </div>
              </div>
            </div>
          </section>
        </main>
      </div>

      {/* How it works + features */}
      <SignInGuide />

      {/* Status bar */}
      <StatusBar />
    </div>
  );
}
