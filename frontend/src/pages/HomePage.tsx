import { useDocumentTitle } from "../hooks/useDocumentTitle";

/** Portfolio, the page users land on after sign-in (/home). Session check comes from RequireLogin; top bar, sidebar and status bar from AppFrame. */
export function HomePage() {
  useDocumentTitle("ZeroRisk | Portfolio");

  // Intentionally empty for now: the portfolio goes here.
  return <main id="home-main" className="min-w-0 flex-1 overflow-y-auto"></main>;
}
