import { useOutletContext } from "react-router";
import type { AuthUser } from "../lib/api";

export interface SignedIn {
  user: AuthUser;
  /** Call this after the balance changes (for example a purchase), so the top bar shows the new one. */
  setBalance: (balance: number) => void;
}

/** For pages inside AppFrame: the signed-in user. RequireLogin only draws the page once the user is known. */
export function useSignedInUser(): SignedIn {
  return useOutletContext<SignedIn>();
}
