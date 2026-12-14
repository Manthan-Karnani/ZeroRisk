export interface AuthUser {
  id: number;
  username: string;
  /** Virtual cash in INR. */
  balance: number;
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
}

/** Asks our backend for news. The backend then makes one call to Marketaux. */
export function fetchNews(): Promise<NewsItem[]> {
  return request<NewsItem[]>("GET", "/api/news");
}

export interface StockPrice {
  symbol: string;
  name: string;
  price: number;
}

/** Asks our backend for the price of one NSE stock. The backend gets it from Yahoo Finance. */
export function fetchStock(symbol: string): Promise<StockPrice> {
  // encodeURIComponent keeps symbols like M&M working inside a web address.
  return request<StockPrice>("GET", `/api/stocks?symbol=${encodeURIComponent(symbol)}`);
}

/** Reply after buying or selling a stock. The names must match OrderResponse.java in the backend. */
export interface OrderResponse {
  symbol: string;
  quantity: number;
  /** The real price of one share. */
  pricePerShare: number;
  /** Cash the user has now. */
  cashLeft: number;
}

/** Buys a stock. We do not send a price: the backend looks it up itself, so it cannot be faked. */
export function buyStock(symbol: string, quantity: number): Promise<OrderResponse> {
  return request<OrderResponse>("POST", "/api/orders/buy", { symbol, quantity });
}

/** Sells a stock the user owns. The backend looks up the price, same as for buying. */
export function sellStock(symbol: string, quantity: number): Promise<OrderResponse> {
  return request<OrderResponse>("POST", "/api/orders/sell", { symbol, quantity });
}

/** One stock the user owns. */
export interface PortfolioItem {
  symbol: string;
  name: string;
  quantity: number;
  /** What the user paid for one share. */
  buyPrice: number;
  /** What one share costs now. */
  price: number;
}

/** Asks our backend for the stocks the signed-in user owns. The list is empty when there are none. */
export function fetchPortfolio(): Promise<PortfolioItem[]> {
  return request<PortfolioItem[]>("GET", "/api/portfolio");
}
