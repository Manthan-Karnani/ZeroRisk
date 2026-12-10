import { useDocumentTitle } from "../hooks/useDocumentTitle";

/** Home (dashboard). Session check comes from RequireLogin; top bar, sidebar and status bar from AppFrame. */
export function HomePage() {
  useDocumentTitle("ZeroRisk | Home");

  // Intentionally empty for now: the dashboard goes here.
  return <main id="home-main" className="min-w-0 flex-1 overflow-y-auto"></main>;
}
