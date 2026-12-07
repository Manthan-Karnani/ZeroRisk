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
        : "Something went wrong. Please try again.";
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
