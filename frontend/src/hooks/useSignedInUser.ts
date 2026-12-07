import { useOutletContext } from "react-router";
import type { AuthUser } from "../lib/api";

/**
 * For pages inside SignedInLayout: the signed-in user, or null while the session
 * is still being checked (the page is invisible until then).
 */
export function useSignedInUser(): AuthUser | null {
  return useOutletContext<AuthUser | null>();
}
