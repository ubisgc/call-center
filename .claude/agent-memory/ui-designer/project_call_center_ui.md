---
name: Call-Center Admin UI — Project Context
description: Angular + Material light theme admin UI for a self-hosted on-call alerting tool using Bankdata brand; design document location and key facts
type: project
---

Angular frontend consuming Quarkus REST backend at `http://localhost:8080`. Auth via Bearer token stored in `sessionStorage`.

Design document: `/mnt/e/mystuff/claude/call-center/doc/ui-design.md`

**Key facts:**
- Desktop-only (min 1024px), no responsive breakpoints in v0.1.1
- Light theme (white background, Bankdata brand navy #0e2436 sidebar) — no dark mode
- Font: Titillium Web (primary) + Source Sans Pro (captions/labels), both from Google Fonts
- Five routes: Dashboard `/`, Teams `/teams`, Team Detail `/teams/:id`, Incidents `/incidents`, Incident Detail `/incidents/:id`, Suppressions `/suppressions`
- All API calls go through a single `ApiService` wrapper with an `AuthInterceptor` that injects the Bearer token

**Why:** Bankdata brand guidelines were applied in v0.1.2 — professional corporate light theme replaces the earlier generic dark theme.

**How to apply:** When implementing or extending the UI, follow the component tree and service interfaces defined in the design doc. All new pages should use the same shell layout (sidebar + top bar).
