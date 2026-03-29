---
name: Call-Center UI Design Decisions v0.1.2
description: Ratified style choices: Angular Material (light theme), Bankdata brand palette, dialog for create / inline for edit, persistent sidebar
type: project
---

**CSS Framework: Angular Material v17+ with custom light theme (Bankdata brand)**
Angular Material chosen over Tailwind CSS because it provides mat-table, mat-dialog, mat-paginator, mat-sort, mat-select, mat-snackbar, and mat-form-field out of the box. Custom light theme defined in `styles/theme.scss` using `mat.define-theme()` with primary palette from `#0e2436`.

**Why:** Building these patterns from scratch with Tailwind would add significant implementation cost. The Bankdata brand calls for a professional light theme, not dark mode.

**Form pattern: Dialogs for create, inline for single-field edits**
Create operations use `mat-dialog` modals. The Team Detail page uses inline editing for `displayName` and `callCapPerHour`. No dedicated edit routes.

**Why:** Dialogs keep list pages clean and allow clean Cancel semantics. Inline editing avoids unnecessary navigation for minor ops-style tweaks.

**Navigation: Persistent left sidebar (240px, navy #0e2436)**
Five nav items with Material icons, white text/icons. Active state: `rgba(255,255,255,0.12)` background highlight (no left border). No collapse/hamburger in v0.1.1.

**Bankdata brand color palette (v0.1.2 — light theme):**
- Primary / sidebar bg: #0e2436 (brand navy)
- Background: #ffffff
- Surface/cards: #f8f9fa with border 1px solid #eeeeee and box-shadow 0 1px 3px rgba(0,0,0,0.08)
- Body text: #181818
- Secondary text: #6b7280
- Borders: #eeeeee
- Status OPEN: #dc2626 / white text
- Status ACKNOWLEDGED: #d97706 / white text
- Status RESOLVED: #16a34a / white text
- Role DEVELOPER: #1d4ed8 / white
- Role PRODUCT_OWNER: #7c3aed / white
- Role MANAGER: #b45309 / white
- Outcome green (ANSWERED/ACKNOWLEDGED): #16a34a
- Outcome amber (NO_ANSWER/BUSY): #d97706
- Outcome red (FAILED): #dc2626
- Outcome blue (INITIATED): #1d4ed8

**Typography:**
- Primary: Titillium Web (Google Font) — all headings (600–700) and body (400)
- Secondary: Source Sans Pro (Google Font) — captions, labels (600, 12–13px)
- All text: -webkit-font-smoothing: antialiased

**How to apply:** Do not change these decisions without explicit user instruction. New pages and components must follow the same patterns. The dark theme (#111318 background, cyan accent) has been fully replaced.
