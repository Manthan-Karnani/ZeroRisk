import { useDocumentTitle } from "../hooks/useDocumentTitle";

/** Home (dashboard). Top bar, sidebar, status bar and session check come from SignedInLayout. */
export function HomePage() {
  useDocumentTitle("ZeroRisk | Home");

  // Intentionally empty for now: the dashboard goes here.
  return <main id="home-main" className="min-w-0 flex-1 overflow-y-auto"></main>;
}
