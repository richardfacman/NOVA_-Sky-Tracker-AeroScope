# AeroScope AI - Aviation Tracking & Spatial Intelligence Web App

AeroScope AI is a real-time aviation tracking and spatial intelligence platform built with Next.js App Router, React 19, TypeScript strict mode, Tailwind CSS, MapLibre GL JS, PostGIS, Zod, Auth.js, Vitest, and Playwright.

---

## Technical Stack & Frameworks
- **Framework:** Next.js 15 (App Router) & React 19
- **Language:** TypeScript Strict (`tsconfig.json` with `strict: true`)
- **Styling:** Tailwind CSS & shadcn/ui components
- **Map Engine:** MapLibre GL JS vector radar canvas
- **Database & Spatial:** PostgreSQL 15 + PostGIS via Drizzle ORM
- **Authentication:** Auth.js (NextAuth) Credentials & Session management
- **Validation:** Zod schemas
- **Testing:** Vitest (Unit/Integration) & Playwright (E2E)

---

## Directory Hierarchy
```text
src/
├── app/          # Next.js App Router pages and API route handlers
├── components/   # UI primitives, map canvas, detail drawers, and charts
├── features/     # Feature-specific components and business logic
├── hooks/        # Custom React hooks
├── lib/          # Utilities, Zod schemas, metar parser, rate limiters, AI tools
├── providers/    # Flight provider abstraction (AirNav REST API & Seeded Demo)
├── services/     # Data services and external API integrations
└── types/        # Normalized TypeScript interface definitions and Zod schemas
tests/
├── unit/         # Vitest unit tests
└── integration/  # Vitest integration tests
e2e/              # Playwright E2E smoke tests and responsive audits
docs/             # Project documentation (setup, architecture, data providers, API, deployment)
```

---

## Execution Scripts

### 1. Run Development Server
```bash
npm run dev
```

### 2. Linting Check
```bash
npm run lint
```

### 3. TypeScript Typecheck
```bash
npm run typecheck
```

### 4. Unit & Integration Test Suite (Vitest)
```bash
npm test
```

### 5. Playwright E2E Smoke Tests
```bash
npm run test:e2e
```

### 6. Production Build
```bash
npm run build
```

### 7. Run Production Server
```bash
npm start
```
