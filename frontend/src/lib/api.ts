export interface AuthUser {
  id: number;
  username: string;
}

export interface Credentials {
  username: string;
  password: string;
}

export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

/** For errors where the backend sent no message of its own. */
function fallbackMessage(status: number): string {
  if (status === 404) {
    // The endpoint does not exist: almost always a backend started before this feature was added.
    return "The server does not have this feature yet. Restart the backend so it runs the latest code.";
  }
  if (status >= 500) {
    // Includes the dev server's proxy failing to reach the backend.
    return `The server had a problem (HTTP ${status}). Check that the backend is running, then try again.`;
  }
  return `Something went wrong (HTTP ${status}). Please try again.`;
}

async function request<T>(method: "GET" | "POST", path: string, body?: unknown): Promise<T> {
  let response: Response;
  try {
    // Same-origin requests send the session cookie automatically.
    response = await fetch(path, {
      method,
      headers: body === undefined ? undefined : { "Content-Type": "application/json" },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, "Cannot reach the server. Please check that the backend is running.");
  }

  const data: unknown = await response.json().catch(() => null);

  if (!response.ok) {
    const message =
      data && typeof data === "object" && "message" in data && typeof data.message === "string"
        ? data.message
        : fallbackMessage(response.status);
    throw new ApiError(response.status, message);
  }
  return data as T;
}

export function login(credentials: Credentials): Promise<AuthUser> {
  return request<AuthUser>("POST", "/api/auth/login", credentials);
}

export function register(credentials: Credentials): Promise<AuthUser> {
  return request<AuthUser>("POST", "/api/auth/register", credentials);
}

/** The signed-in user, or null when nobody is signed in. */
export async function currentUser(): Promise<AuthUser | null> {
  try {
    return await request<AuthUser>("GET", "/api/auth/me");
  } catch (err) {
    if (err instanceof ApiError && err.status === 401) return null;
    throw err;
  }
}

export async function logout(): Promise<void> {
  await request<null>("POST", "/api/auth/logout");
}

export interface NewsItem {
  title: string;
  description: string | null;
  url: string;
  imageUrl: string | null;
  source: string | null;
  publishedAt: string;
  /** "in" (India) or "us" (fallback when there is no Indian news). */
  market: string;
  symbols: string[];
}

export interface NewsResponse {
  /** Today's date in IST, e.g. "2026-12-07". */
  date: string;
  /** Last successful update today, or null if none yet. */
  updatedAt: string | null;
  articles: NewsItem[];
}

/** Today's news from our backend (which caches Marketaux; this never calls Marketaux directly). */
export function fetchNews(): Promise<NewsResponse> {
  return request<NewsResponse>("GET", "/api/news");
}
