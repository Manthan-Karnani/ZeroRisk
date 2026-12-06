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
│   ├── vite.config.ts        Dev server; forwards /api to the backend
│   └── src/
│       ├── main.ts           Login page logic
│       ├── lib/api.ts        Calls to the backend API
│       ├── lib/theme.ts      Light / dark mode switch
│       └── styles/
│           ├── theme.css     Color palette (CSS variables)
│           └── main.css      Tailwind setup + palette-to-Tailwind mapping
└── backend/                  Spring Boot (Maven)
    └── src/main/java/com/zerorisk/
        ├── auth/             Register + login endpoints
        ├── user/             User table + repository
        ├── config/           BCrypt password hashing
        └── common/           Error responses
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
| POST   | `/api/auth/login`    | `{ "username", "password" }` | `200 { "id", "username" }` | `400` invalid input, `401` wrong credentials |

Errors are always returned as `{ "message": "..." }`.

Rules:
- Username: 3 to 50 characters; letters, numbers, spaces, `.`, `_`, `-`. Unique (case-insensitive).
- Password: 8 to 72 characters. Stored only as a BCrypt hash (cost 12), never as plain text.

---

## UI design system and color palette

Minimal, institutional, low-glare fintech UI with **Light Mode** (default) and **Dark Mode** ("Obsidian Terminal").

Principles:
- No neon colors, heavy drop shadows, or glossy gradients.
- Flat surfaces with `1px solid` hairline borders.
- Strict semantic color use: green and red are **only** for market data, P&L, charts and Buy/Sell.
- No emojis anywhere in the UI.

The palette lives in `frontend/src/styles/theme.css`. Dark mode is switched on by `<html data-theme="dark">`.

### CSS custom properties

```css
:root {
  /* =========================================
     LIGHT MODE ("Institutional Crisp")
     ========================================= */

  /* Backgrounds & Surfaces */
  --bg-canvas: #F8FAFC;           /* Main app viewport background (Cool Alabaster) */
  --bg-surface: #FFFFFF;          /* Cards, chart containers, order tickets, modals */
  --bg-surface-subtle: #F1F5F9;   /* Table row hover, secondary panels, input backgrounds */
  --bg-surface-active: #E2E8F0;   /* Selected tab or active dropdown item */

  /* Borders & Dividers */
  --border-subtle: #E2E8F0;       /* Primary 1px grid dividers and card borders */
  --border-strong: #CBD5E1;       /* Input borders, active focus outlines */

  /* Typography */
  --text-primary: #0F172A;        /* Main headings, prices, ticker symbols, active values */
  --text-secondary: #475569;      /* Subtitles, table headers, form labels */
  --text-muted: #94A3B8;          /* Timestamps, placeholders, disabled states */
  --text-inverse: #FFFFFF;        /* Text on solid primary/semantic buttons */

  /* Brand & Interactive Accents */
  --brand-primary: #1E40AF;       /* Primary CTAs, active nav indicator, links (Oxford Blue) */
  --brand-primary-hover: #1E3A8A; /* Hover state for primary actions */
  --brand-primary-tint: rgba(30, 64, 175, 0.08); /* Subtle active pill background */

  /* Paper Trading Mode Indicator */
  --paper-accent: #B45309;        /* Text/icon color for "PAPER / SANDBOX" badge */
  --paper-tint: rgba(180, 83, 9, 0.10);   /* Background for paper mode banner/badge */
  --paper-border: rgba(180, 83, 9, 0.25); /* Border for paper mode badge */

  /* Semantic Market Colors (Strictly for data, P&L, charts, Buy/Sell) */
  --market-bull: #059669;         /* Profit, positive %, Buy button, bullish candles */
  --market-bull-hover: #047857;   /* Buy button hover */
  --market-bull-tint: rgba(5, 150, 105, 0.10); /* Positive % badge background */

  --market-bear: #DC2626;         /* Loss, negative %, Sell button, bearish candles */
  --market-bear-hover: #B91C1C;   /* Sell button hover */
  --market-bear-tint: rgba(220, 38, 38, 0.10); /* Negative % badge background */

  /* Chart Specific */
  --chart-grid: #F1F5F9;
  --chart-crosshair: #94A3B8;
  --chart-volume-bull: rgba(5, 150, 105, 0.25);
  --chart-volume-bear: rgba(220, 38, 38, 0.25);
}

[data-theme="dark"], .dark {
  /* =========================================
     DARK MODE ("Obsidian Terminal")
     ========================================= */

  /* Backgrounds & Surfaces */
  --bg-canvas: #0B0E11;           /* Main app viewport background (Deep Charcoal Slate) */
  --bg-surface: #131722;          /* Cards, chart containers, order tickets, modals */
  --bg-surface-subtle: #1E222D;   /* Table row hover, secondary panels, input backgrounds */
  --bg-surface-active: #2A2E39;   /* Selected tab or active dropdown item */

  /* Borders & Dividers */
  --border-subtle: #2A2E39;       /* Primary 1px grid dividers and card borders */
  --border-strong: #363A45;       /* Input borders, active focus outlines */

  /* Typography */
  --text-primary: #E2E8F0;        /* Main headings, prices, ticker symbols (Soft Off-White) */
  --text-secondary: #848E9C;      /* Subtitles, table headers, form labels */
  --text-muted: #475569;          /* Timestamps, placeholders, disabled states */
  --text-inverse: #FFFFFF;        /* Text on solid primary/semantic buttons */

  /* Brand & Interactive Accents */
  --brand-primary: #2563EB;       /* Primary CTAs, active nav indicator, links (Royal Blue) */
  --brand-primary-hover: #1D4ED8; /* Hover state for primary actions */
  --brand-primary-tint: rgba(37, 99, 235, 0.15); /* Subtle active pill background */

  /* Paper Trading Mode Indicator */
  --paper-accent: #F59E0B;        /* Text/icon color for "PAPER / SANDBOX" badge */
  --paper-tint: rgba(217, 119, 6, 0.14);  /* Background for paper mode banner/badge */
  --paper-border: rgba(217, 119, 6, 0.30);/* Border for paper mode badge */

  /* Semantic Market Colors (Desaturated for zero eye fatigue) */
  --market-bull: #0ECB81;         /* Profit, positive %, Buy button, bullish candles */
  --market-bull-hover: #0BB572;   /* Buy button hover */
  --market-bull-tint: rgba(14, 203, 129, 0.12); /* Positive % badge background */

  --market-bear: #F6465D;         /* Loss, negative %, Sell button, bearish candles */
  --market-bear-hover: #E0354C;   /* Sell button hover */
  --market-bear-tint: rgba(246, 70, 93, 0.12);  /* Negative % badge background */

  /* Chart Specific */
  --chart-grid: #1E222D;
  --chart-crosshair: #475569;
  --chart-volume-bull: rgba(14, 203, 129, 0.22);
  --chart-volume-bear: rgba(246, 70, 93, 0.22);
}
```

### Tailwind class names

`frontend/src/styles/main.css` maps the variables to Tailwind colors, so they can be used as normal
utility classes (`bg-*`, `text-*`, `border-*`, `ring-*`). They switch automatically with the theme.

| Tailwind name      | CSS variable            | Example class              |
|--------------------|-------------------------|----------------------------|
| `canvas`           | `--bg-canvas`           | `bg-canvas`                |
| `surface`          | `--bg-surface`          | `bg-surface`               |
| `surface-subtle`   | `--bg-surface-subtle`   | `bg-surface-subtle`        |
| `surface-active`   | `--bg-surface-active`   | `bg-surface-active`        |
| `line`             | `--border-subtle`       | `border-line`              |
| `line-strong`      | `--border-strong`       | `border-line-strong`       |
| `ink`              | `--text-primary`        | `text-ink`                 |
| `ink-secondary`    | `--text-secondary`      | `text-ink-secondary`       |
| `ink-muted`        | `--text-muted`          | `text-ink-muted`           |
| `ink-inverse`      | `--text-inverse`        | `text-ink-inverse`         |
| `brand`            | `--brand-primary`       | `bg-brand`, `text-brand`   |
| `brand-hover`      | `--brand-primary-hover` | `hover:bg-brand-hover`     |
| `brand-tint`       | `--brand-primary-tint`  | `bg-brand-tint`            |
| `paper`            | `--paper-accent`        | `text-paper`               |
| `paper-tint`       | `--paper-tint`          | `bg-paper-tint`            |
| `paper-line`       | `--paper-border`        | `border-paper-line`        |
| `bull`             | `--market-bull`         | `text-bull`, `bg-bull`     |
| `bull-hover`       | `--market-bull-hover`   | `hover:bg-bull-hover`      |
| `bull-tint`        | `--market-bull-tint`    | `bg-bull-tint`             |
| `bear`             | `--market-bear`         | `text-bear`, `bg-bear`     |
| `bear-hover`       | `--market-bear-hover`   | `hover:bg-bear-hover`      |
| `bear-tint`        | `--market-bear-tint`    | `bg-bear-tint`             |

Chart variables (`--chart-*`) are read directly by the charting code, not through Tailwind.
