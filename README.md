# ZeroRisk

A paper trading platform for the Indian stock market. Users trade equity shares with virtual money,
with no real money involved. Futures & Options will be added later.

## Tech stack

| Layer    | Technology                                              |
|----------|---------------------------------------------------------|
| Frontend | React 19, React Router, Tailwind CSS v4, TypeScript, built with Vite |
| Backend  | Java 21+, Spring Boot 4                                 |
| Database | MySQL 8+                                                |

## Project structure

```
ZeroRisk/
├── frontend/                 React + Tailwind + TypeScript (Vite), single-page app
│   ├── index.html            The only HTML page; React draws every screen inside it
│   ├── vite.config.ts        Dev server; forwards /api to the backend
│   └── src/
│       ├── main.tsx          Starts React and the router
│       ├── App.tsx           Routes: / (sign in), /home, /news
│       ├── pages/            SignInPage, HomePage, NewsPage
│       ├── components/       Shared UI: RequireLogin (session check), AppFrame (top bar, sign out),
│       │                     Sidebar, StatusBar, ThemeToggle, Ticker, HeroChart, NewsCard
│       ├── hooks/            useDocumentTitle, useSignedInUser
│       ├── lib/api.ts        Calls to the backend API
│       ├── lib/theme.ts      Light / dark mode switch
│       ├── lib/hero-chart.ts Animated (simulated) chart on the login page
│       ├── lib/market-clock.ts IST clock + NSE open/closed status
│       └── styles/
│           ├── theme.example.css  Placeholder color palette (used if theme.css is missing)
│           └── main.css      Tailwind setup + color-variable-to-Tailwind mapping
├── backend/                  Spring Boot (Maven)
│   └── src/main/java/com/zerorisk/
│       ├── auth/             Register, login, session endpoints
│       ├── news/             Hourly Marketaux news fetch, stored in MySQL, served at /api/news
│       ├── user/             User table + repository
│       ├── config/           BCrypt password hashing
│       └── common/           Error responses
└── resources/                Project resources (images, reference material)
```

## Running locally

### Prerequisites

- Java 21 or newer, Maven
- Node.js 20 or newer
- MySQL 8 (macOS: `brew install mysql` then `brew services start mysql`)

### 1. Backend (port 8080)

Secrets go in `backend/.env` (git-ignored, never commit it):

```
MARKETAUX_API_TOKEN=your_marketaux_token
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

```bash
cd backend      # .env is read from the folder the backend is started in
mvn spring-boot:run
```

The `zerorisk` database and the `users` table are created automatically on first start.

Run the tests (they use an in-memory database, so MySQL is not required):

```bash
mvn test
```

### 2. Frontend (port 5173)

```bash
cd frontend
npm install      # first time only
npm run dev
```

Open http://localhost:5173

## API

| Method | Path                 | Body                       | Success                      | Errors |
|--------|----------------------|----------------------------|------------------------------|--------|
| POST   | `/api/auth/register` | `{ "username", "password" }` | `201 { "id", "username" }` | `400` invalid input, `409` username taken |
| POST   | `/api/auth/login`    | `{ "username", "password" }` | `200 { "id", "username" }` + session cookie | `400` invalid input, `401` wrong credentials |
| GET    | `/api/auth/me`       | none                         | `200 { "id", "username" }` | `401` not signed in |
| POST   | `/api/auth/logout`   | none                         | `204`                        | none |
| GET    | `/api/news`          | none                         | `200 { "date", "updatedAt", "articles": [...] }` | `401` not signed in |

Signed-in state is a server-side HTTP session. The browser holds only an HttpOnly `JSESSIONID`
cookie (7 days). Sessions are kept in memory, so restarting the backend signs everyone out.

Errors are always returned as `{ "message": "..." }`.

Rules:
- Username: 3 to 50 characters; letters, numbers, spaces, `.`, `_`, `-`. Unique (case-insensitive).
- Password: 8 to 72 characters. Stored only as a BCrypt hash (cost 12), never as plain text.

## News (Marketaux free plan)

The backend, not the browser, talks to Marketaux, so the token never reaches users. The News page only
reads our own `/api/news`, so opening it never uses a Marketaux call.

- Checks every 5 minutes, but calls Marketaux at most once an hour (failed calls count too).
- Indian market news (`countries=in`); US news only if a call returns no Indian news.
- Hard stop at 24 calls per IST day (free plan allows 25). Also stops for the day if Marketaux
  reports 0 calls left or "limit reached" (HTTP 402).
- Call count and times are stored in MySQL (`news_fetch_state`), so restarts never reset the counter.
- At the first check after midnight IST, the previous day's news is deleted and a fresh call is made.
- Tests never call Marketaux (`marketaux.enabled=false`, fake provider).
