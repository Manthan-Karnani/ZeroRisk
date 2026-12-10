import { useOutletContext } from "react-router";
import type { AuthUser } from "../lib/api";

/**
 * For pages inside AppFrame: the signed-in user. RequireLogin only draws the page once
 * the session is confirmed, so in practice this is never null.
 */
export function useSignedInUser(): AuthUser | null {
  return useOutletContext<AuthUser | null>();
}
