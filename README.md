# ZeroRisk

A paper trading platform for the Indian stock market. Users trade equity shares with virtual money,
with no real money involved. Futures & Options will be added later.

## Tech stack

| Layer    | Technology                                              |
|----------|---------------------------------------------------------|
| Frontend | HTML, Tailwind CSS v4, TypeScript, built with Vite      |
| Backend  | Java 21+, Spring Boot 4                                 |
| Database | MySQL 8+                                                |

## Project structure

```
ZeroRisk/
├── frontend/                 HTML + Tailwind + TypeScript (Vite)
│   ├── index.html            Login / create-account page
│   ├── home.html             Home page (signed-in users only)
│   ├── vite.config.ts        Dev server; forwards /api to the backend
│   └── src/
│       ├── main.ts           Login page logic
│       ├── home.ts           Home page logic (session check, sign out)
│       ├── lib/api.ts        Calls to the backend API
│       ├── lib/theme.ts      Light / dark mode switch
│       ├── lib/hero-chart.ts Animated (simulated) chart on the login page
│       ├── lib/status-bar.ts IST clock + NSE open/closed status
│       └── styles/
│           ├── theme.example.css  Placeholder color palette (used if theme.css is missing)
│           └── main.css      Tailwind setup + color-variable-to-Tailwind mapping
├── backend/                  Spring Boot (Maven)
│   └── src/main/java/com/zerorisk/
│       ├── auth/             Register + login endpoints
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

```bash
cd backend
# If your MySQL root user has a password:
export DB_PASSWORD=your_mysql_password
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

Signed-in state is a server-side HTTP session. The browser holds only an HttpOnly `JSESSIONID`
cookie (7 days). Sessions are kept in memory, so restarting the backend signs everyone out.

Errors are always returned as `{ "message": "..." }`.

Rules:
- Username: 3 to 50 characters; letters, numbers, spaces, `.`, `_`, `-`. Unique (case-insensitive).
- Password: 8 to 72 characters. Stored only as a BCrypt hash (cost 12), never as plain text.
