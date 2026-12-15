import { useDocumentTitle } from "../hooks/useDocumentTitle";

/** Get more dummy cash (/get-cash). Blank for now, we will add things here later. */
export function GetCashPage() {
  useDocumentTitle("ZeroRisk | Get more dummy cash");

  return <main className="min-w-0 flex-1 overflow-y-auto px-4 py-8 sm:px-8 lg:px-12"></main>;
}
