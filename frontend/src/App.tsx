import { Navigate, Route, Routes } from "react-router";
import { SignedInLayout } from "./components/SignedInLayout";
import { HomePage } from "./pages/HomePage";
import { NewsPage } from "./pages/NewsPage";
import { SignInPage } from "./pages/SignInPage";

/** Which page is shown for which address. */
export function App() {
  return (
    <Routes>
      <Route path="/" element={<SignInPage />} />

      {/* Pages behind sign-in share one frame: top bar, sidebar, status bar and the session check. */}
      <Route element={<SignedInLayout />}>
        <Route path="/home" element={<HomePage />} />
        <Route path="/news" element={<NewsPage />} />
      </Route>

      {/* Old addresses from before the switch to React keep working (bookmarks, history). */}
      <Route path="/index.html" element={<Navigate to="/" replace />} />
      <Route path="/home.html" element={<Navigate to="/home" replace />} />
      <Route path="/news.html" element={<Navigate to="/news" replace />} />

      {/* Anything else (including Market, not built yet) goes to sign in, which sends signed-in users home. */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
