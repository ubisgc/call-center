# Call-Center Admin UI — Design Document (v0.1.2)

> Angular frontend for the Call-Center alerting service.
> Backend API contract: [openapi.yaml](openapi.yaml)
> Target: self-hosted, desktop-first, single admin user or small ops team.

---

## Table of Contents

1. [Overall Layout](#1-overall-layout)
2. [Color Palette & Typography](#2-color-palette--typography)
3. [Page-by-Page Wireframes](#3-page-by-page-wireframes)
4. [Shared Components](#4-shared-components)
5. [Angular Component Tree](#5-angular-component-tree)
6. [Angular Services](#6-angular-services)
7. [UI/UX Notes](#7-uiux-notes)
8. [Style Decisions](#8-style-decisions)

---

## 1. Overall Layout

### Shell Structure

The application uses a **persistent left sidebar** with a fixed top bar and a scrollable main content area. The sidebar is always visible on desktop (min-width: 1024px). There is no collapsed/hamburger mode for v0.1.1 — this is a desktop-only admin tool.

```
┌─────────────────────────────────────────────────────────────────┐
│  TOP BAR                                                        │
│  [≡ Call-Center]                          [● API Key]  [v0.1.1]│
├──────────────┬──────────────────────────────────────────────────┤
│              │                                                  │
│  SIDEBAR     │  MAIN CONTENT AREA                               │
│  (240px)     │  (flex-grow, max-width: 1200px, centered)        │
│              │                                                  │
│  Dashboard   │                                                  │
│  Teams       │                                                  │
│  Incidents   │                                                  │
│  Suppressions│                                                  │
│              │                                                  │
│              │                                                  │
│              │                                                  │
└──────────────┴──────────────────────────────────────────────────┘
```

### Top Bar

- **Left**: App name "Call Center" in medium-weight type, preceded by a phone handset icon (`call` Material icon, rendered in `#0e2436`). This is a static title, not a home link.
- **Right**: `[key] API Key` button — shows the first 8 characters of the stored token followed by `...` if a token is set (e.g., `sk-abc123...`), or `Set API Key` in amber if no token is stored. Clicking opens `ApiKeyDialog`. Next to it, a small `v0.1.1` version label in `#6b7280`.

Top bar height: `64px`. Background: `#ffffff`. Bottom border: `1px solid #eeeeee`. No elevation shadow on top bar.

### Sidebar Navigation

Width: `240px`. Background: `#0e2436` (Bankdata brand navy). Text and icons: `#ffffff`. Active item: white text, `rgba(255,255,255,0.12)` background highlight, no left border (highlight alone is sufficient contrast against the navy).

| Icon (Material)   | Label          | Route          |
|-------------------|----------------|----------------|
| `dashboard`       | Dashboard      | `/`            |
| `groups`          | Teams          | `/teams`       |
| `warning_amber`   | Incidents      | `/incidents`   |
| `block`           | Suppressions   | `/suppressions`|

Sidebar items are `48px` tall, `16px` horizontal padding, `24px` icon, `14px` label with `500` weight. The active state uses `routerLinkActive="active"`.

Below the nav items, pinned to the bottom of the sidebar: a small status line showing `● Connected` in green-400 or `● Disconnected` in red-400, based on whether the last API call succeeded. This is a purely visual indicator updated by `ApiService`.

---

## 2. Color Palette & Typography

### CSS Custom Properties (defined on `:root`)

```css
--color-primary:        #0e2436;   /* Bankdata brand navy — primary actions, sidebar bg, buttons */
--color-primary-hover:  #16344f;   /* Slightly lighter navy for hover states */
--color-background:     #ffffff;   /* Page background */
--color-surface:        #f8f9fa;   /* Cards, mat-card backgrounds */
--color-border:         #eeeeee;   /* Dividers, table borders, card borders */
--color-text-primary:   #181818;   /* Main body text */
--color-text-secondary: #6b7280;   /* Labels, captions, muted values */
--color-text-disabled:  #9ca3af;   /* Placeholder, disabled */
```

The theme is **light** (white background). There is no dark mode for v0.1.1. The sidebar uses the brand navy `#0e2436` as its background — white text and icons provide the required contrast there.

### Status Colors (for `StatusBadge`)

| Status         | Background  | Text      | CSS var name              |
|----------------|-------------|-----------|---------------------------|
| OPEN           | `#dc2626`   | `#ffffff` | `--status-open-*`         |
| ACKNOWLEDGED   | `#d97706`   | `#ffffff` | `--status-ack-*`          |
| RESOLVED       | `#16a34a`   | `#ffffff` | `--status-resolved-*`     |

### Role Badge Colors (for `RoleBadge`)

| Role           | Background  | Text      |
|----------------|-------------|-----------|
| DEVELOPER      | `#1d4ed8`   | `#ffffff` |
| PRODUCT_OWNER  | `#7c3aed`   | `#ffffff` |
| MANAGER        | `#b45309`   | `#ffffff` |

### Call Outcome Colors (for `OutcomeBadge`)

| Outcome        | Background  | Text      | Meaning                    |
|----------------|-------------|-----------|----------------------------|
| INITIATED      | `#1d4ed8`   | `#ffffff` | Call started               |
| ANSWERED       | `#16a34a`   | `#ffffff` | Call picked up             |
| ACKNOWLEDGED   | `#16a34a`   | `#ffffff` | Acknowledged via DTMF 1    |
| NO_ANSWER      | `#d97706`   | `#ffffff` | No pickup                  |
| BUSY           | `#d97706`   | `#ffffff` | Line busy                  |
| FAILED         | `#dc2626`   | `#ffffff` | Technical failure          |
| ESCALATED      | `#7c3aed`   | `#ffffff` | DTMF 9 pressed             |

### Typography

**Font families** (both loaded via Google Fonts):

```css
--font-primary:   'Titillium Web', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
--font-secondary: 'Source Sans Pro', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
```

All text is rendered with `-webkit-font-smoothing: antialiased` and `font-feature-settings: 'kern' 1`.

| Token          | Font             | Size    | Weight | Usage                                 |
|----------------|------------------|---------|--------|---------------------------------------|
| `headline-5`   | Titillium Web    | 24px    | 700    | Page titles (h1 per page)             |
| `headline-6`   | Titillium Web    | 20px    | 600    | Card titles, section headings         |
| `subtitle-1`   | Titillium Web    | 16px    | 600    | Table column headers                  |
| `body-1`       | Titillium Web    | 16px    | 400    | Table cell body text                  |
| `body-2`       | Titillium Web    | 14px    | 400    | Secondary info                        |
| `caption`      | Source Sans Pro  | 12px    | 600    | Timestamps, metadata, muted labels    |
| `button`       | Titillium Web    | 14px    | 600    | All button labels                     |

Monospace font (system `monospace`): used for UUIDs, regex patterns, phone numbers, and DTMF responses. No custom monospace family required.

---

## 3. Page-by-Page Wireframes

### 3.1 Dashboard (`/`)

**Purpose:** At-a-glance status overview. First page seen after auth.

#### Layout

```
┌──────────────────────────────────────────────────────────────┐
│  Dashboard                                     [Refresh ↺]   │
├──────────────┬─────────────────┬───────────────┬─────────────┤
│  OPEN        │  ACKNOWLEDGED   │  RESOLVED     │  ON-CALL    │
│  ┌────────┐  │  ┌───────────┐  │  ┌─────────┐  │  ┌───────┐  │
│  │   3    │  │  │     1     │  │  │   47    │  │  │   4   │  │
│  │ open   │  │  │ ack'd     │  │  │resolved │  │  │ teams │  │
│  └────────┘  │  └───────────┘  │  └─────────┘  │  └───────┘  │
└──────────────┴─────────────────┴───────────────┴─────────────┘

  Recent Incidents (last 10)
┌──────────────────────────────────────────────────────────────────────────────┐
│  Alert Name       Team        STF                Status   Opened        │ Act│
├──────────────────────────────────────────────────────────────────────────────┤
│  HighErrorRate    payments    checkout-service   [OPEN]   10 min ago    │[Ack]
│  DiskFull         infra       —                  [OPEN]   25 min ago    │[Ack]
│  LatencySpike     payments    api-gateway        [ACK]    1 hr ago      │    │
│  ...                                                                         │
└──────────────────────────────────────────────────────────────────────────────┘
                                                       [View all incidents →]
```

#### Summary Cards

Four `mat-card` elements in a `display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px` container.

- **OPEN card**: White card with a `3px solid #dc2626` top border accent. Count in `#dc2626`, label "open incidents" in `--color-text-secondary`.
- **ACKNOWLEDGED card**: White card with a `3px solid #d97706` top border accent. Count in `#d97706`, label "awaiting resolution".
- **RESOLVED card**: White card with a `3px solid #16a34a` top border accent. Count in `#16a34a`, label "resolved (all time)".
- **ON-CALL card**: White card with a `3px solid #0e2436` top border accent. Count in `#0e2436`, label "teams with on-call set".

Each card is `min-height: 120px`, centered content (flexbox column, justify-content: center), `16px` padding, `border-radius: 8px`.

The OPEN count pulses with a subtle CSS animation (`opacity: 0.7 → 1 → 0.7`, 2s loop) when count > 0. This is the only animation in the app.

#### Recent Incidents Table

`mat-table` below the cards. Columns: Alert Name, Team, STF, Status (`StatusBadge`), Opened (relative time), Actions.

- **Opened** column: show relative time ("10 min ago", "2 hr ago") using Angular's `DatePipe` with a custom pipe wrapping `date-fns/formatDistanceToNow`. On hover, show the full ISO timestamp in a `matTooltip`.
- **Actions** column: shows a small `[Ack]` `mat-stroked-button` (color: warn, size: small) only when `status === 'OPEN'`. Clicking opens `AcknowledgeDialog` (see Incident List section).
- Entire row is clickable and navigates to `/incidents/:id`. Use `cursor: pointer` and hover row background.
- The "View all incidents →" link at the bottom right navigates to `/incidents`.

#### Empty State

If no incidents at all: `EmptyState` component with icon `check_circle` (green), message "No incidents yet. The system is quiet."

#### Loading State

Replace cards with `mat-card` skeletons using CSS shimmer animation (gray gradient strip scrolling left to right). Replace table with 5 rows of skeleton `<tr>` with gray placeholder blocks.

#### Error State

Replace content with a centered `mat-card` containing a red `error_outline` icon, "Failed to load dashboard data", and a "Retry" `mat-button`.

---

### 3.2 Team List (`/teams`)

**Purpose:** Browse all teams, create new teams.

#### Layout

```
┌────────────────────────────────────────────────────────────┐
│  Teams                                    [+ New Team]     │
├────────────────────────────────────────────────────────────┤
│  Name          Display Name     Cap/hr   Members  On-Call  │
├────────────────────────────────────────────────────────────┤
│  payments      Payments Team    5        3        Alice    │
│  infra         Infra Team       10       5        Bob      │
│  platform      Platform Team    5        2        —        │
└────────────────────────────────────────────────────────────┘
```

#### Table

`mat-table` with `mat-sort` on Name and Display Name columns.

| Column       | Content                                                          |
|--------------|------------------------------------------------------------------|
| Name         | `code` styled text (monospace, small)                            |
| Display Name | Regular body text                                                |
| Cap/hr       | Integer, right-aligned                                           |
| Members      | Count from `members.length`                                      |
| On-Call      | `currentOnCall.name` or `—` (en-dash) if null                   |

- Entire row navigates to `/teams/:id` on click. `cursor: pointer`.
- No checkbox/multi-select in v0.1.1.

#### New Team Button

`mat-raised-button` with `color="primary"`, icon `add`, label "New Team". Positioned in the page title row (flexbox, space-between). Clicking opens `TeamCreateDialog`.

#### TeamCreateDialog

`mat-dialog`, width `480px`.

```
┌──────────────────────────────────────────────────┐
│  New Team                                    [✕] │
├──────────────────────────────────────────────────┤
│                                                  │
│  Name *          [________________________]       │
│  (matches alert label "team", lowercase slug)     │
│                                                  │
│  Display Name *  [________________________]       │
│                                                  │
│  Calls / Hour    [__5_]  (default: 5, min: 1)    │
│                                                  │
├──────────────────────────────────────────────────┤
│                          [Cancel]  [Create Team] │
└──────────────────────────────────────────────────┘
```

- "Name" field: `pattern: /^[a-z0-9_-]+$/`, required. Hint text: "Lowercase slug — must match Grafana `team` label."
- "Display Name": required, max 100 chars.
- "Calls / Hour": `type=number`, min 1, default 5.
- On submit: POST `/admin/teams`. On success: close dialog, reload list, show snackbar "Team created."
- On API error: show inline error below form (`mat-error`), keep dialog open.

#### Empty State

`EmptyState` with icon `groups`, message "No teams yet.", action button "Create your first team" that opens `TeamCreateDialog`.

#### Loading / Error States

Same pattern as Dashboard: skeleton rows for loading, centered error card with retry for errors.

---

### 3.3 Team Detail (`/teams/:id`)

**Purpose:** View and edit a team, manage its members and on-call schedule.

#### Layout

```
┌─────────────────────────────────────────────────────────────────┐
│  ← Teams   /   Payments Team                    [Delete Team]   │
├──────────────────────────────────────────────────────────────┤
│  TEAM INFO                                                      │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │  Name:          payments                                  │  │
│  │  Display Name:  [Payments Team____________] [Save]        │  │
│  │  Calls/Hour:    [_5_]                       [Save]        │  │
│  └───────────────────────────────────────────────────────────┘  │
│                                                                 │
│  MEMBERS                                          [+ Add Member]│
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  Name     Role              Phone             Actions    │   │
│  ├──────────────────────────────────────────────────────────┤   │
│  │  Alice    [DEVELOPER]       +45XX•••5678      [Remove]   │   │
│  │  Bob      [PRODUCT_OWNER]   +45XX•••1234      [Remove]   │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ON-CALL SCHEDULE                              [+ Add Entry]    │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │  Member   From                Until             Actions  │   │
│  ├──────────────────────────────────────────────────────────┤   │
│  │  Alice    2026-03-29 08:00   Indefinite          [Remove]│   │
│  │  Bob      2026-03-30 08:00   2026-03-31 08:00    [Remove]│   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

#### Team Info Card

`mat-card` at top. The `name` field is displayed as read-only text (not an input) — it cannot be changed after creation because it is the key used in Grafana labels.

`displayName` and `callCapPerHour` are inline editable fields. Each field sits in its own row with a single "Save" `mat-button` to its right. Saving calls PUT `/admin/teams/:id` with only the changed field. Success shows a `mat-snackbar` "Saved." The inline approach (not a dialog) reduces friction for minor edits.

**Delete Team button**: `mat-stroked-button`, color `warn`, positioned in the page header row (top-right). Clicking opens `ConfirmDialog` with "Delete team payments? This cannot be undone." On confirm: DELETE `/admin/teams/:id`, navigate back to `/teams`, show snackbar "Team deleted."

#### Members Table

`mat-table`. Columns: Name, Role (`RoleBadge`), Phone (monospace, show `maskedPhone` as-is from API), Actions.

- **Remove button**: `mat-icon-button` with `delete_outline` icon, color `warn`. Opens `ConfirmDialog` "Remove Alice from Payments Team?". On confirm: DELETE `/admin/teams/:id/members/:memberId`. Reload members.
- No editing of existing members (phone/role changes require remove + re-add).

**Add Member Dialog** (`MemberAddDialog`):

```
┌──────────────────────────────────────────────────┐
│  Add Member                                  [✕] │
├──────────────────────────────────────────────────┤
│                                                  │
│  Name *          [________________________]       │
│                                                  │
│  Phone *         [________________________]       │
│  (E.164 format, e.g. +4512345678)                │
│                                                  │
│  Role            [DEVELOPER           ▼]         │
│                  DEVELOPER                        │
│                  PRODUCT_OWNER                    │
│                  MANAGER                          │
│                                                  │
├──────────────────────────────────────────────────┤
│                          [Cancel]  [Add Member]  │
└──────────────────────────────────────────────────┘
```

- Phone field: hint "E.164 format: +4512345678". Pattern validation: `/^\+[1-9]\d{7,14}$/`.
- Role: `mat-select`, default DEVELOPER.
- On submit: POST `/admin/teams/:id/members`. On success: close dialog, reload members, snackbar "Member added."

#### On-Call Schedule Table

`mat-table`. Columns: Member (name), From (formatted datetime), Until (formatted datetime or "Indefinite"), Actions.

- **Currently active entry**: highlighted with a left accent border (`2px solid #0e2436`). "Active" chip (`mat-chip`, `background: #16a34a`, white text) appended to the Member name cell.
- **Remove button**: `mat-icon-button`, `delete_outline`, opens `ConfirmDialog`. On confirm: DELETE `/admin/teams/:id/schedule/:entryId`.
- Entries are sorted by `validFrom` ascending.

**Add On-Call Entry Dialog** (`OnCallAddDialog`):

```
┌──────────────────────────────────────────────────┐
│  Add On-Call Entry                           [✕] │
├──────────────────────────────────────────────────┤
│                                                  │
│  Name *          [________________________]       │
│                                                  │
│  Phone *         [________________________]       │
│  (E.164 format)                                  │
│                                                  │
│  Valid From      [2026-03-29T08:00_______]        │
│  (defaults to now if left empty)                 │
│                                                  │
│  Valid Until     [________________________]        │
│  (leave empty for indefinite)                    │
│                                                  │
├──────────────────────────────────────────────────┤
│                     [Cancel]  [Add Entry]        │
└──────────────────────────────────────────────────┘
```

- Valid From / Until: `<input type="datetime-local">` wrapped in `mat-form-field`. The value is converted to ISO-8601 before sending.
- If Valid Until is blank, omit the field from the request body (backend defaults to null/indefinite).
- On submit: POST `/admin/teams/:id/schedule`. On success: close dialog, reload schedule.

#### Empty States

- No members: `EmptyState` with icon `person_off`, message "No members on this team." with "Add Member" action.
- No schedule entries: `EmptyState` with icon `event_busy`, message "No on-call schedule entries." with "Add Entry" action.

---

### 3.4 Incident List (`/incidents`)

**Purpose:** Paginated view of all incidents with filtering and inline acknowledge.

#### Layout

```
┌──────────────────────────────────────────────────────────────────────┐
│  Incidents                                                           │
├──────────────────────────────────────────────────────────────────────┤
│  [Team: All ▼]  [Status: All ▼]                         [Clear ✕]   │
├──────────────────────────────────────────────────────────────────────┤
│  Alert Name     Team      STF           Status   Opened      Ack'd  │
├──────────────────────────────────────────────────────────────────────┤
│  HighErrorRate  payments  checkout-svc  [OPEN]   10 min ago  —       │ [Ack]
│  DiskFull       infra     —             [OPEN]   25 min ago  —       │ [Ack]
│  LatencySpike   payments  api-gateway   [ACK]    1 hr ago    Alice   │
│  OOMKilled      platform  worker        [RESOL]  3 hr ago    Bob     │
├──────────────────────────────────────────────────────────────────────┤
│                      [< Prev]  Page 1 of 5  [Next >]                 │
└──────────────────────────────────────────────────────────────────────┘
```

#### Filter Bar

A horizontal strip above the table. Uses `mat-select` for both filters.

- **Team select**: Populated by GET `/admin/teams`. Options: "All teams" (no filter) + one option per team using `displayName`. Changing the filter resets to page 0 and reloads.
- **Status select**: Options: "All statuses", "OPEN", "ACKNOWLEDGED", "RESOLVED".
- **Clear button** (icon `close`): visible only when at least one filter is active. Resets both filters to "All".
- Filter state is reflected in the URL as query params (`?team=payments&status=OPEN`) so the page is bookmarkable and survives browser refresh.

#### Table

| Column      | Content                                                     |
|-------------|-------------------------------------------------------------|
| Alert Name  | Plain text                                                  |
| Team        | Plain text (`name` slug, monospace small)                   |
| STF         | Plain text, or `—` if null                                  |
| Status      | `StatusBadge`                                               |
| Opened      | Relative time + full timestamp on hover tooltip             |
| Ack'd By    | `acknowledgedBy` (phone, monospace) or `—` if not ack'd     |
| Actions     | `[Ack]` button, visible only when `status === 'OPEN'`       |

- Entire row navigates to `/incidents/:id` on click. Actions column is non-propagating (`event.stopPropagation()`).
- `[Ack]` is a `mat-stroked-button` (warn color, small). Clicking opens `AcknowledgeDialog`.

**AcknowledgeDialog**:

```
┌──────────────────────────────────────────────────┐
│  Acknowledge Incident                        [✕] │
├──────────────────────────────────────────────────┤
│  HighErrorRate — payments                        │
│                                                  │
│  Note (optional)                                 │
│  [________________________________________]       │
│  [________________________________________]       │
│                                                  │
├──────────────────────────────────────────────────┤
│                [Cancel]  [Acknowledge]           │
└──────────────────────────────────────────────────┘
```

- Note field: `mat-textarea`, 2 rows, optional.
- On confirm: POST `/admin/incidents/:id/acknowledge` with `{ note }` (or empty body if no note). On success: close dialog, update row status in table, show snackbar "Incident acknowledged."
- On 409 (already acknowledged): show inline error "This incident has already been acknowledged." Keep dialog open.

#### Pagination

`mat-paginator` with `pageSize: 20`, `pageSizeOptions: [10, 20, 50]`. Bound to the API's `page` and `size` params. `totalElements` from the response drives the paginator.

#### Empty State

When filtered results return zero rows: `EmptyState` with icon `search_off`, message "No incidents match the current filters." with a "Clear filters" link.

When no incidents exist at all: `EmptyState` with icon `check_circle`, message "No incidents on record."

---

### 3.5 Incident Detail (`/incidents/:id`)

**Purpose:** Full incident context with call attempt history.

#### Layout

```
┌───────────────────────────────────────────────────────────────────┐
│  ← Incidents  /  HighErrorRate                       [Acknowledge]│
├───────────────────────────────────────────────────────────────────┤
│  INCIDENT METADATA                                                │
│  ┌─────────────────────────────────────────────────────────────┐  │
│  │  ID:          3fa85f64-...   [copy icon]                    │  │
│  │  Alert:       HighErrorRate                                 │  │
│  │  Team:        payments  →  (link to /teams/:id)             │  │
│  │  STF:         checkout-service                              │  │
│  │  Status:      [OPEN]                                        │  │
│  │  Description: Error rate above 10% for the last 5 minutes   │  │
│  │  Opened:      2026-03-29 10:32:14 UTC  (10 min ago)         │  │
│  │  Ack'd at:    —                                             │  │
│  │  Ack'd by:    —                                             │  │
│  └─────────────────────────────────────────────────────────────┘  │
│                                                                   │
│  CALL ATTEMPTS                                                    │
│  ┌───┬──────────────────────────────────────────────────────────┐ │
│  │ 1 │  [INITIATED→ANSWERED→ACKNOWLEDGED]                       │ │
│  │   │  Alice  •  +45XX•••5678  •  12s  •  DTMF: 1             │ │
│  │   │  Initiated: 10:32:20  •  Ended: 10:32:32                │ │
│  ├───┼──────────────────────────────────────────────────────────┤ │
│  │ 2 │  [NO_ANSWER]                                             │ │
│  │   │  Bob  •  +45XX•••9999  •  30s  •  —                     │ │
│  │   │  Initiated: 10:32:55  •  Ended: 10:33:25                │ │
│  └───┴──────────────────────────────────────────────────────────┘ │
└───────────────────────────────────────────────────────────────────┘
```

#### Incident Metadata Card

Two-column definition list inside a `mat-card` (`background: #f8f9fa`, `border: 1px solid #eeeeee`, `box-shadow: 0 1px 3px rgba(0,0,0,0.08)`). Left column is a label in `--color-text-secondary` (Source Sans Pro 600, 13px), right column is the value in `--color-text-primary`.

- **ID**: monospace font. A `content_copy` icon button after the value copies the UUID to clipboard and shows a snackbar "Copied to clipboard."
- **Team**: rendered as a hyperlink to `/teams/:id` only if the team can be resolved from the teams list. Falls back to plain text.
- **STF**: plain text or `—`.
- **Description**: full width below the two-column grid, italic, `--color-text-secondary`.
- **Status**: `StatusBadge`.
- **Ack'd at / Ack'd by**: shows formatted datetime and the acknowledger's value (phone or "via API"), or `—`.
- **Acknowledge button**: `mat-raised-button`, color `warn`, in the page header row. Hidden (or disabled with tooltip "Already acknowledged") when status is not OPEN.

#### Call Attempts Timeline

A vertical list rendered as a `mat-card` per attempt (or a single `mat-card` with a list). Each attempt row shows:

- Attempt number in a gray circle badge on the left (`36px` circle, `background: #f8f9fa`, `border: 1px solid #eeeeee`).
- `OutcomeBadge` for the final outcome.
- Target name and masked phone (monospace).
- Duration in seconds ("12s") if `durationSeconds` is non-null, else `—`.
- DTMF response if non-null ("DTMF: 1"), else omitted.
- `initiatedAt` and `endedAt` timestamps on a second line in caption style (Source Sans Pro 600, 12px, `--color-text-secondary`).

The vertical list uses a thin left border (`2px solid #eeeeee`) with the attempt number circles overlaid on it, giving a timeline appearance.

If `callAttempts` is empty: `EmptyState` with icon `phone_missed`, message "No call attempts recorded."

#### Loading / Error States

Full-page skeleton (card-shaped) for loading. Error card with retry for errors.

---

### 3.6 Suppression Rules (`/suppressions`)

**Purpose:** Create and manage alert suppression windows (e.g., maintenance).

#### Layout

```
┌──────────────────────────────────────────────────────────────────────┐
│  Suppression Rules                              [+ New Rule]         │
├──────────────────────────────────────────────────────────────────────┤
│  [ ] Active only                                                     │
├──────────────────────────────────────────────────────────────────────┤
│  Team      Alert Pattern  STF Pattern  Reason              From—Until│
├──────────────────────────────────────────────────────────────────────┤
│  payments  .*             checkout-svc  Maintenance 22–04  Mar 28–29 │ [Del]
│  (global)  HighErrorRate  —             Investigating       Mar 29 →∞│ [Del]
├──────────────────────────────────────────────────────────────────────┤
```

#### Filter Toggle

A `mat-slide-toggle` labeled "Active rules only" at the top. When toggled, passes `activeOnly=true` to the API. Default is off (show all rules).

#### Table

| Column         | Content                                                               |
|----------------|-----------------------------------------------------------------------|
| Team           | `teamName` slug (monospace) or "(global)" in muted text if null      |
| Alert Pattern  | Regex string in monospace font                                        |
| STF Pattern    | Regex string in monospace, or `—` if null                            |
| Reason         | Plain text, or `—` if null. Truncate at 40 chars with `...` tooltip  |
| Valid From     | Formatted date/time                                                   |
| Valid Until    | Formatted date/time or "Indefinite"                                   |
| Status         | "Active" chip (green) if currently active, "Expired" chip (gray) if past, "Upcoming" chip (blue) if not yet started |
| Actions        | `mat-icon-button` with `delete` icon, color warn                      |

Delete opens `ConfirmDialog` "Delete this suppression rule?". On confirm: DELETE `/admin/suppressions/:id`.

**Currently active rows** (now is between `validFrom` and `validUntil`, or `validUntil` is null and `validFrom` has passed) get a `3px solid #d97706` left border to draw attention against the white background.

#### New Rule Dialog (`SuppressionCreateDialog`)

```
┌──────────────────────────────────────────────────────┐
│  New Suppression Rule                            [✕] │
├──────────────────────────────────────────────────────┤
│                                                      │
│  Team (optional)      [____________________ ▼]       │
│  Leave blank to suppress globally                    │
│                                                      │
│  Alert Pattern *      [.*_________________]           │
│  Java regex matched against alertname                │
│                                                      │
│  STF Pattern          [____________________]          │
│  Java regex, leave blank to match any STF            │
│                                                      │
│  Reason               [____________________]          │
│                                                      │
│  Valid From           [2026-03-29T22:00_____]         │
│  (defaults to now if empty)                          │
│                                                      │
│  Valid Until          [____________________]          │
│  (leave blank for indefinite)                        │
│                                                      │
├──────────────────────────────────────────────────────┤
│                        [Cancel]  [Create Rule]       │
└──────────────────────────────────────────────────────┘
```

- **Team select**: `mat-select`, options from GET `/admin/teams`, plus a "— Global (all teams) —" option that sends `teamName: null`.
- **Alert Pattern**: required, default value `.*`. Monospace input. Hint: "Java regex — e.g. `.*`, `HighErrorRate`, `High.*`"
- **STF Pattern**: optional. Monospace input. Hint: "Regex matched against the `stf` label. Leave blank to match any."
- **Valid From / Until**: `<input type="datetime-local">`, converted to ISO-8601.
- On submit: POST `/admin/suppressions`. On success: close dialog, reload list, snackbar "Suppression rule created."

#### Empty State

`EmptyState` with icon `notifications_active`, message "No suppression rules. Alerts will be processed normally."

---

## 4. Shared Components

### 4.1 StatusBadge

A `mat-chip` (non-interactive, `disableRipple`) that maps an incident status to a color pair.

```typescript
// Usage: <app-status-badge [status]="incident.status" />
@Input() status: 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED';
```

Renders as a pill with `border-radius: 12px`, `padding: 2px 10px`, `font-size: 12px`, `font-weight: 500`, `letter-spacing: 0.3px`. Background and text color come from CSS vars defined per status. No border.

Labels displayed: "OPEN", "ACKNOWLEDGED" → "ACK'D" (truncated for table fit), "RESOLVED".

### 4.2 RoleBadge

Same structure as `StatusBadge`.

```typescript
// Usage: <app-role-badge [role]="member.role" />
@Input() role: 'DEVELOPER' | 'PRODUCT_OWNER' | 'MANAGER';
```

Labels: "Developer", "Product Owner", "Manager".

### 4.3 OutcomeBadge

Same structure, seven possible values.

```typescript
// Usage: <app-outcome-badge [outcome]="attempt.outcome" />
@Input() outcome: 'INITIATED' | 'ANSWERED' | 'NO_ANSWER' | 'BUSY' | 'FAILED' | 'ACKNOWLEDGED' | 'ESCALATED';
```

Labels: human-readable with spaces ("No Answer", "In Progress", etc.).

### 4.4 ConfirmDialog

A generic confirmation dialog used before any destructive action.

```typescript
// Opened via MatDialog.open(ConfirmDialogComponent, { data })
interface ConfirmDialogData {
  title: string;          // e.g. "Delete Team"
  message: string;        // e.g. "Delete team payments? This cannot be undone."
  confirmLabel?: string;  // default: "Delete"
  confirmColor?: 'warn' | 'primary'; // default: 'warn'
}
```

Layout:
```
┌──────────────────────────────────────────┐
│  Delete Team                         [✕]│
├──────────────────────────────────────────┤
│  Delete team payments?                   │
│  This cannot be undone.                  │
├──────────────────────────────────────────┤
│                     [Cancel]  [Delete]   │
└──────────────────────────────────────────┘
```

Returns `true` from `afterClosed()` on confirm, `false`/undefined on cancel. Callers subscribe to the result and take action only on `true`.

### 4.5 ApiKeyDialog

Shown automatically on app startup if no token is in `sessionStorage`. Also openable from the top bar button.

```
┌──────────────────────────────────────────────┐
│  API Key                                 [✕] │
├──────────────────────────────────────────────┤
│  Enter the Bearer token for the              │
│  Call-Center admin API.                      │
│                                              │
│  API Key *  [________________________________]│
│             (input type="password")           │
│                                              │
│  [ ] Show key                                │
│                                              │
├──────────────────────────────────────────────┤
│              [Clear & Logout]  [Save Key]    │
└──────────────────────────────────────────────┘
```

- The input defaults to `type="password"`. The "Show key" checkbox toggles to `type="text"`.
- **Save Key**: stores the value in `sessionStorage` via `AuthService`, closes the dialog, triggers a refresh of the current page's data.
- **Clear & Logout**: removes the token from `sessionStorage`, closes the dialog, shows the dialog again immediately (since auth is required).
- The dialog cannot be closed via backdrop click or Escape if no token is currently stored (`disableClose: true` when `!authService.hasToken()`).

### 4.6 EmptyState

A centered block displayed inside tables/lists when there is no data.

```typescript
@Input() icon: string;          // Material icon name
@Input() message: string;       // Primary message
@Input() actionLabel?: string;  // Optional CTA button label
@Output() action = new EventEmitter<void>();
```

Visual: icon at `48px` in `--color-text-disabled` (`#9ca3af`), message in `--color-text-secondary` (`#6b7280`) body-1, optional `mat-button` below. Total height `200px`, vertically centered. Used inside a `<tr><td [colSpan]="columnCount">` in tables.

---

## 5. Angular Component Tree

```
AppComponent                          (root shell, sidebar + top bar + router-outlet)
├── SidebarComponent                  (nav links, connection status)
├── TopBarComponent                   (app title, ApiKeyDialog trigger, version)
│
├── DashboardComponent          /
│   ├── SummaryCardComponent    (x4, reusable stat card)
│   ├── RecentIncidentsTableComponent
│   │   ├── StatusBadgeComponent
│   │   └── AcknowledgeDialogComponent  (dialog)
│   └── EmptyStateComponent
│
├── TeamListComponent           /teams
│   ├── TeamCreateDialogComponent  (dialog)
│   └── EmptyStateComponent
│
├── TeamDetailComponent         /teams/:id
│   ├── MemberAddDialogComponent    (dialog)
│   ├── OnCallAddDialogComponent    (dialog)
│   ├── ConfirmDialogComponent      (dialog, shared)
│   ├── RoleBadgeComponent
│   └── EmptyStateComponent
│
├── IncidentListComponent       /incidents
│   ├── StatusBadgeComponent
│   ├── AcknowledgeDialogComponent  (dialog)
│   └── EmptyStateComponent
│
├── IncidentDetailComponent     /incidents/:id
│   ├── StatusBadgeComponent
│   ├── OutcomeBadgeComponent
│   ├── AcknowledgeDialogComponent  (dialog)
│   └── EmptyStateComponent
│
└── SuppressionListComponent    /suppressions
    ├── SuppressionCreateDialogComponent  (dialog)
    ├── ConfirmDialogComponent            (dialog, shared)
    └── EmptyStateComponent

Shared (declared in SharedModule, exported for use anywhere):
  StatusBadgeComponent
  RoleBadgeComponent
  OutcomeBadgeComponent
  ConfirmDialogComponent
  ApiKeyDialogComponent
  EmptyStateComponent
```

### Module Structure

```
AppModule
  imports: [AppRoutingModule, SharedModule, CoreModule, MaterialModule]

CoreModule (singleton services, HTTP interceptors)
  providers: [AuthService, ApiService, TeamService, IncidentService, SuppressionService]

SharedModule
  declarations: [StatusBadgeComponent, RoleBadgeComponent, OutcomeBadgeComponent,
                 ConfirmDialogComponent, ApiKeyDialogComponent, EmptyStateComponent]
  exports: same as declarations

MaterialModule
  imports + exports: MatTableModule, MatCardModule, MatButtonModule, MatIconModule,
                     MatInputModule, MatSelectModule, MatDialogModule, MatSnackBarModule,
                     MatChipsModule, MatTooltipModule, MatPaginatorModule, MatSortModule,
                     MatSlideToggleModule, MatProgressSpinnerModule
```

### Routing Table

```typescript
const routes: Routes = [
  { path: '',            component: DashboardComponent },
  { path: 'teams',       component: TeamListComponent },
  { path: 'teams/:id',   component: TeamDetailComponent },
  { path: 'incidents',   component: IncidentListComponent },
  { path: 'incidents/:id', component: IncidentDetailComponent },
  { path: 'suppressions', component: SuppressionListComponent },
  { path: '**',          redirectTo: '' },
];
```

All routes are protected by an `AuthGuard` that checks `AuthService.hasToken()`. If no token, the guard opens `ApiKeyDialog` instead of navigating away (returns `false` after dialog opens, then re-attempts navigation when token is saved).

---

## 6. Angular Services

### 6.1 AuthService

Location: `src/app/core/auth.service.ts`

Responsibilities:
- Store and retrieve the Bearer token from `sessionStorage` (key: `cc_api_key`).
- Expose `hasToken(): boolean` and `getToken(): string | null`.
- Expose a `token$: BehaviorSubject<string | null>` so `TopBarComponent` can reactively show/hide the "Set API Key" warning.

```typescript
interface AuthService {
  getToken(): string | null;
  setToken(token: string): void;
  clearToken(): void;
  hasToken(): boolean;
  token$: BehaviorSubject<string | null>;
}
```

No HTTP calls. No persistence beyond `sessionStorage` (token is lost on tab close — intentional for this self-hosted tool).

### 6.2 ApiService

Location: `src/app/core/api.service.ts`

Responsibilities:
- Wrap `HttpClient` with a base URL (`http://localhost:8080`) and auth header injection.
- Expose typed `get<T>`, `post<T>`, `put<T>`, `delete<void>` methods.
- On 401 responses: open `ApiKeyDialog` automatically (inject `MatDialog`), complete the observable with an error.
- Update a `connected$: BehaviorSubject<boolean>` that `SidebarComponent` reads for the status indicator.

```typescript
interface ApiService {
  get<T>(path: string, params?: HttpParams): Observable<T>;
  post<T>(path: string, body: unknown): Observable<T>;
  put<T>(path: string, body: unknown): Observable<T>;
  delete(path: string): Observable<void>;
}
```

Base URL is read from an Angular environment variable (`environment.apiBaseUrl = 'http://localhost:8080'`), so it can be overridden for different deployments without recompilation.

**HTTP Interceptor** (`AuthInterceptor`): provided in `CoreModule`. Intercepts all outgoing requests, reads the token from `AuthService`, and adds `Authorization: Bearer <token>`. This keeps auth concerns out of every service method.

### 6.3 TeamService

Location: `src/app/core/team.service.ts`

```typescript
interface TeamService {
  listTeams(): Observable<Team[]>;
  getTeam(id: string): Observable<Team>;
  createTeam(req: CreateTeamRequest): Observable<Team>;
  updateTeam(id: string, req: UpdateTeamRequest): Observable<Team>;
  deleteTeam(id: string): Observable<void>;

  listMembers(teamId: string): Observable<TeamMember[]>;
  addMember(teamId: string, req: AddMemberRequest): Observable<TeamMember>;
  removeMember(teamId: string, memberId: string): Observable<void>;

  getOnCall(teamId: string): Observable<OnCallEntry | null>;
  listSchedule(teamId: string): Observable<OnCallEntry[]>;
  addScheduleEntry(teamId: string, req: SetOnCallRequest): Observable<OnCallEntry>;
  removeScheduleEntry(teamId: string, entryId: string): Observable<void>;
}
```

### 6.4 IncidentService

Location: `src/app/core/incident.service.ts`

```typescript
interface IncidentService {
  listIncidents(params: IncidentFilterParams): Observable<IncidentPage>;
  getIncident(id: string): Observable<Incident>;
  acknowledgeIncident(id: string, note?: string): Observable<Incident>;
}

interface IncidentFilterParams {
  team?: string;
  status?: 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED';
  page?: number;
  size?: number;
}
```

### 6.5 SuppressionService

Location: `src/app/core/suppression.service.ts`

```typescript
interface SuppressionService {
  listRules(team?: string, activeOnly?: boolean): Observable<SuppressionRule[]>;
  createRule(req: CreateSuppressionRequest): Observable<SuppressionRule>;
  deleteRule(id: string): Observable<void>;
}
```

---

## 7. UI/UX Notes

### Form Validation Rules

| Field               | Rules                                                                          |
|---------------------|--------------------------------------------------------------------------------|
| Team name           | Required. Pattern: `/^[a-z0-9_-]+$/`. Max 50 chars. Hint: "Lowercase slug matching Grafana team label." |
| Team displayName    | Required. Max 100 chars.                                                       |
| Team callCapPerHour | Required. Integer. Min 1. Default 5.                                           |
| Member name         | Required. Max 100 chars.                                                       |
| Member phone        | Required. Pattern: `/^\+[1-9]\d{7,14}$/`. Hint: "E.164 format: +4512345678." |
| Member role         | Required. Enum select.                                                         |
| Alert name pattern  | Required. Default `.*`. No client-side regex validation (Java regex, not JS).  |
| STF pattern         | Optional. No client-side regex validation. Hint: "Java regex or leave blank."  |
| Valid From datetime | Optional. Must be a valid datetime if provided.                                |
| Valid Until datetime| Optional. If both From and Until are provided, Until must be after From.       |

All required fields show `mat-error` below the field when touched and invalid. Forms are submitted only when valid (`form.valid`). "Save" / "Create" buttons are disabled while the form is invalid or a request is in-flight.

While a request is in-flight (between submit and response), the confirm button shows a `mat-spinner` (diameter 18) in place of its label, and the form fields are disabled to prevent double-submit.

### Date/Time Display

All timestamps from the API are ISO-8601 UTC strings (e.g., `2026-03-29T10:32:14Z`).

Display rules:
- **Relative time** (tables, recent lists): use `date-fns` `formatDistanceToNow` with `{ addSuffix: true }`. Examples: "10 minutes ago", "3 hours ago", "2 days ago".
- **Absolute time** (detail pages, hover tooltips on relative times): format as `dd MMM yyyy HH:mm:ss 'UTC'` using `date-fns` `format` after converting to UTC. Example: "29 Mar 2026 10:32:14 UTC".
- **Datetime inputs**: `<input type="datetime-local">` renders in the browser's local timezone. Before sending to the API, convert using `new Date(value).toISOString()` to get UTC ISO-8601.
- **Null validUntil**: display as "Indefinite" (not a dash) everywhere — this is a meaningful state ("this schedule entry or suppression runs forever").

### Pagination Controls

Provided by `mat-paginator`. Settings:
- Default page size: 20.
- Page size options: `[10, 20, 50]`.
- `showFirstLastButtons: true`.
- The paginator is placed below the table, right-aligned.
- When the filter changes, `pageIndex` is reset to 0.
- The current page and page size are reflected in URL query params (`?page=0&size=20`) so that refreshing the page preserves pagination state.

### Phone Number Display

Phone numbers are displayed exactly as returned by the API (`maskedPhone` on `TeamMember`, partially masked `targetPhone` on `CallAttempt`). The UI does not do any additional masking or formatting. Use `font-family: monospace` for all phone numbers to improve scannability.

The phone field in "Add Member" and "Add On-Call Entry" dialogs takes the full E.164 number. The API stores and returns a masked version — the plain number is never returned after creation.

### Null/Missing Field Display

| Scenario                   | Display                          |
|----------------------------|----------------------------------|
| `stf` is null              | `—` (en-dash, U+2013)            |
| `validUntil` is null       | "Indefinite"                     |
| `acknowledgedAt` is null   | `—`                              |
| `acknowledgedBy` is null   | `—`                              |
| `reason` is null           | `—`                              |
| `dtmfResponse` is null     | Omit the field entirely          |
| `durationSeconds` is null  | `—`                              |
| `endedAt` is null          | "In progress" (italic, muted)    |
| Team has no on-call set    | `—` in Teams table; banner in Team Detail: "No on-call person set for this team." |

### Snackbar Notifications

All success and error feedback uses `MatSnackBar`:
- **Success**: duration 3000ms, no action button, positioned bottom-center.
- **Error** (non-form, e.g., network failure on delete): duration 5000ms, "Dismiss" action button, `panelClass: 'snackbar-error'` (red-tinted background).
- Form errors are shown inline via `mat-error`, not snackbar.

### API Error Code Handling

| Error code            | UX action                                                               |
|-----------------------|-------------------------------------------------------------------------|
| UNAUTHORIZED          | Open `ApiKeyDialog` automatically                                       |
| ALREADY_ACKNOWLEDGED  | Show inline dialog error "This incident has already been acknowledged." |
| TEAM_NOT_FOUND        | Snackbar error "Team not found. It may have been deleted."              |
| INCIDENT_NOT_FOUND    | Snackbar error + navigate back to `/incidents`                          |
| All other errors      | Snackbar with `ErrorResponse.message`                                   |

---

## 8. Style Decisions

### CSS Framework: Angular Material

**Decision**: Use **Angular Material** (v17+) with a custom light theme based on the Bankdata brand palette.

**Rationale**: This is an Angular project. Angular Material provides `mat-table`, `mat-dialog`, `mat-paginator`, `mat-sort`, `mat-select`, `mat-snackbar`, and `mat-form-field` — all of which are essential components used on every page. Using Material means zero custom table/dialog/form implementations. The component API is stable, well-documented, and accessible by default (ARIA attributes, keyboard navigation, focus management). Tailwind CSS would require building all of these patterns from scratch.

A custom Material light theme is defined in `styles/theme.scss` using `mat.define-theme()` with a primary palette derived from `#0e2436`. Background tokens are set to `#ffffff`; `mat-card` components use `background: #f8f9fa` with `border: 1px solid #eeeeee` and `box-shadow: 0 1px 3px rgba(0,0,0,0.08)`. The Bankdata navy is used for all primary action colors (raised buttons, focus rings, active form fields). The sidebar is styled independently with `background: #0e2436` and white text — it sits outside the Material surface hierarchy and requires its own CSS block rather than a theme override.

### Form Entry Pattern: Dialog Modals for Create, Inline for Edit

**Decision**: Use **dialog modals** for all create operations and **inline editing** for single-field updates on the Team Detail page.

**Rationale**: Create dialogs keep the list page clean and focused. They allow multi-field forms with a clear "Cancel" escape hatch. Inline editing on the Team Detail page (displayName, callCapPerHour) avoids navigating away from a page you are already on just to change one value. The asymmetry is justified by use case: creates happen rarely, minor edits happen frequently.

Full team-level edit forms (a dedicated `/teams/:id/edit` route) are not used in v0.1.1 because there are only two editable fields. If more fields are added, a dedicated edit page should replace inline editing.

### Navigation: Sidebar

**Decision**: Use a **persistent left sidebar** (already confirmed in requirements).

**Rationale**: Five top-level destinations are best served by a sidebar that stays visible at all times. A top navigation bar would be too narrow for label + icon combinations at this item count and would conflict with the top bar. The sidebar also reserves horizontal space for future additions (e.g., Settings, Users) without restructuring the layout. The 240px sidebar is a small cost on a 1280px+ desktop screen.

---

*End of UI Design Document — v0.1.2*
