import { Navigate, Route, Routes } from "react-router";
import { RequireLogin } from "./components/RequireLogin";
import { GetCashPage } from "./pages/GetCashPage";
import { HomePage } from "./pages/HomePage";
import { MarketPage } from "./pages/MarketPage";
import { NewsPage } from "./pages/NewsPage";
import { SignInPage } from "./pages/SignInPage";

/** Which page is shown for which address. */
export function App() {
  return (
    <Routes>
      <Route path="/" element={<SignInPage />} />

      {/* Pages behind sign-in: RequireLogin checks the session, then draws the shared frame (AppFrame). */}
      <Route element={<RequireLogin />}>
        <Route path="/home" element={<HomePage />} />
        <Route path="/market" element={<MarketPage />} />
        <Route path="/news" element={<NewsPage />} />
        <Route path="/get-cash" element={<GetCashPage />} />
      </Route>

      {/* Old addresses from before the switch to React keep working (bookmarks, history). */}
      <Route path="/index.html" element={<Navigate to="/" replace />} />
      <Route path="/home.html" element={<Navigate to="/home" replace />} />
      <Route path="/news.html" element={<Navigate to="/news" replace />} />

      {/* Anything else goes to sign in, which sends signed-in users home. */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
