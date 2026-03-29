# Call-Center Architecture

> A self-hosted phone alerting service for Grafana LGTM — designed for cost control, team ownership, and operational simplicity.

---

## Table of Contents

1. [Overall Architecture](#1-overall-architecture)
2. [Alert Flow (End-to-End)](#2-alert-flow-end-to-end)
3. [Routing Logic](#3-routing-logic)
4. [On-Call Model](#4-on-call-model)
5. [Cost Control](#5-cost-control)
6. [Alert Filtering and Deduplication](#6-alert-filtering-and-deduplication)
7. [Call Experience](#7-call-experience)
8. [Error Handling](#8-error-handling)
9. [Data Model](#9-data-model)
10. [Extensions and Roadmap](#10-extensions-and-roadmap)
11. [Trade-offs](#11-trade-offs)

---

## 1. Overall Architecture

### Placement in the LGTM Stack

```
┌─────────────────────────────────────────────────────────────────┐
│                        Grafana LGTM Stack                       │
│                                                                 │
│  Loki (logs)   Mimir (metrics)   Tempo (traces)   Grafana UI   │
│        └──────────────┴──────────────┘                │        │
│                         Alertmanager / Grafana Alerting         │
└──────────────────────────────┬──────────────────────────────────┘
                               │ HTTP POST (webhook)
                               ▼
              ┌────────────────────────────────┐
              │          call-center           │
              │                                │
              │  ┌──────────┐  ┌────────────┐  │
              │  │ Webhook  │  │  Decision  │  │
              │  │ Receiver │─▶│   Engine   │  │
              │  └──────────┘  └─────┬──────┘  │
              │                      │          │
              │  ┌───────────────────▼────────┐ │
              │  │       State Store          │ │
              │  │  (dedup / rate limiting)   │ │
              │  └────────────────────────────┘ │
              │                      │          │
              │  ┌───────────────────▼────────┐ │
              │  │      Routing Engine        │ │
              │  │  (team → on-call lookup)   │ │
              │  └───────────────────┬────────┘ │
              └──────────────────────┼──────────┘
                                     │ Voice API call
                                     ▼
                          ┌─────────────────┐
                          │  Twilio / Voice │
                          │    Provider     │
                          └────────┬────────┘
                                   │ Phone call
                                   ▼
                          ┌─────────────────┐
                          │   On-call eng.  │
                          └─────────────────┘
```

### Components and Responsibilities

| Component | Responsibility |
|---|---|
| **Webhook Receiver** | Accept and validate inbound alert payloads from Grafana. Authenticate requests (shared secret / HMAC). Normalize payload to internal format. |
| **Decision Engine** | Evaluate whether an alert should trigger a call. Apply filtering, deduplication, rate limiting, and suppression rules. |
| **State Store** | Persist alert fingerprints, deduplication windows, call attempt history, and incident state. Dedup and rate-limit state held in-memory (Java maps, transient); incidents and call history in the persistent DB. |
| **Routing Engine** | Resolve `team` label to the current on-call person(s). Look up phone numbers. Handle missing team / no on-call scenarios. |
| **Call Dispatcher** | Invoke the voice provider API (Twilio). Manage call lifecycle, retries, and acknowledgement handling. |
| **Config Store** | Store team definitions, on-call schedules, suppression rules, and guardrail configuration. Can be a simple database or YAML-backed config. |

---

## 2. Alert Flow (End-to-End)

```
Grafana Alert fires
        │
        ▼
[1] Webhook POST received by call-center
    - Validate HMAC / shared secret
    - Parse payload: alertname, team, stf, alertDescription, status
        │
        ▼
[2] Normalize alert
    - Build internal AlertEvent object
    - Use fingerprint from Alertmanager payload (required field)
        │
        ▼
[3] Deduplication check
    - Is this fingerprint already active? (within cooldown window)
    - YES → discard, return 200 OK (idempotent)
    - NO  → continue
        │
        ▼
[4] Suppression check
    - Does the alert match a suppression rule? (maintenance window, explicit rule)
    - YES → discard, log
    - NO  → continue
        │
        ▼
[5] Rate limit check
    - Has this team exceeded N calls in the last T minutes?
    - YES → suppress and log
    - NO  → continue
        │
        ▼
[6] Routing lookup
    - Resolve team → current on-call person
    - Retrieve phone number
    - If not found → trigger fallback (see Section 8)
        │
        ▼
[7] Initiate call via Twilio
    - Build TwiML message with alertname, team, description
    - Include DTMF prompt: "Press 1 to acknowledge"
    - Register webhook for status callback
        │
        ▼
[8] Call outcome handling
    - ACKNOWLEDGED (pressed 1) → mark incident as acknowledged, stop retries
    - NO ANSWER / BUSY      → wait retry interval, attempt again (up to max retries)
    - ALL RETRIES EXHAUSTED → escalate (next person in chain, or fallback channel)
        │
        ▼
[9] Incident closed
    - When alert resolves (status=resolved webhook), mark incident as resolved
    - Log final state for audit
```

---

## 3. Routing Logic

### Team → On-Call Resolution

The `team` label in the alert payload is the primary routing key.

```
alert.team = "payments"
        │
        ▼
TeamConfig["payments"]
  ├── services: [checkout, invoicing, refunds]
  ├── on_call_schedule_id: "sched-payments-primary"
  └── fallback_schedule_id: "sched-payments-fallback"
        │
        ▼
OnCallSchedule["sched-payments-primary"]
  └── current_on_call → { name: "Alice", phone: "+45..." }
```

### Multi-Service per Team

Multiple services (identified via `stf` / system ID) can belong to the same team. The routing is resolved at the **team level**, not the service level. This keeps the model simple and team-owned.

If a team wants service-specific routing in the future, the data model supports extending `TeamConfig` with per-service overrides:

```
TeamConfig["payments"]
  └── service_overrides:
        "checkout" → on_call_schedule_id: "sched-checkout-specialist"
```

### Routing Decision Priority

1. Service-specific schedule (if configured)
2. Team primary schedule
3. Team fallback schedule
4. Global fallback (admin / platform team)

---

## 4. On-Call Model

### v1 — Team Member Roster + Static Schedule

Each team owns an explicit **member roster**. A team member has a name, phone number, and role:

| Role | Description |
|---|---|
| `DEVELOPER` | Software engineer; primary on-call candidate for technical alerts |
| `PRODUCT_OWNER` | Product owner; escalation target for business-critical incidents |
| `MANAGER` | Engineering manager; last-resort escalation before global fallback |

On-call schedule entries reference a roster member by ID — the member's phone and name are resolved at call time. This ensures phone numbers are maintained in one place and on-call history accurately records who was called.

```
Team: "payments"
  members:
    - Alice  DEVELOPER  +45 XXXX XXXX
    - Bob    DEVELOPER  +45 YYYY YYYY
    - Carol  PRODUCT_OWNER  +45 ZZZZ ZZZZ

  schedule:
    - { member: Alice, validFrom: 2026-03-24T08:00Z, validUntil: 2026-03-31T08:00Z }
    - { member: Bob,   validFrom: 2026-03-31T08:00Z, validUntil: null }
```

The admin API exposes endpoints to manage both the member roster and the schedule independently. Teams update assignments themselves via the admin UI or REST API.

### Avoiding Unnecessary Calls

- Only one person is called at a time.
- Backup is only tried after the primary has been attempted (with retries).
- A global on-call-active flag per incident prevents double-calling.

### Avoiding Unnecessary Calls

- Only one person is called at a time.
- Backup is only tried after the primary has been attempted (with retries).
- A global on-call-active flag per incident prevents double-calling.

### Extension Path

| Phase | Capability |
|---|---|
| v1 | Static assignment per team, manually maintained |
| v2 | Rotation schedules (weekly handover, defined in config) |
| v3 | Calendar-based schedules with overrides (vacation, sick) |
| v4 | Multi-layer escalation chains with time delays |
| v5 | Integration with external schedule tools (PagerDuty schedules import, iCal) |

The data model (see Section 9) is designed to accommodate v2–v4 without structural breaking changes.

---

## 5. Cost Control

Cost control is critical. The primary cost drivers are:
- **Twilio per-minute call fees** (typically $0.01–$0.05/min)
- **Compute and storage** (minimal for self-hosted)

### Guardrails

| Guardrail | Mechanism |
|---|---|
| **Global call cap** | Hard limit: max N calls per hour across all teams. Excess alerts are logged and optionally sent to a Slack channel instead. |
| **Per-team call cap** | Max M calls per team per rolling hour window. Prevents one noisy team from consuming all budget. |
| **Deduplication window** | Same alert fingerprint cannot trigger more than one call within a configurable cooldown (e.g. 30 minutes). |
| **Max retries per incident** | Each incident has a maximum retry count (e.g. 3 attempts). After exhaustion, escalate via non-voice channel. |
| **Short call messages** | TTS messages kept under 30 seconds to minimize per-minute billing. |
| **Resolve suppression** | A resolved alert that fires again within X minutes is treated as a flap and suppressed. |
| **Business hours override** | Optional: downgrade severity for non-critical alerts outside business hours, reducing call volume. |

### Budget Monitoring

- Log every call attempt with duration and outcome.
- Expose a `/metrics` endpoint for Grafana to visualize call volume and cost trends.
- Optionally set a Twilio spending limit at the account level as a hard ceiling.

---

## 6. Alert Filtering and Deduplication

### When NOT to Call

| Condition | Action |
|---|---|
| Alert severity is not `critical` | Drop or log only — do not call |
| Alert status is `resolved` (no prior call) | Drop — no need to call for a resolve with no active incident |
| Fingerprint is within deduplication window | Drop — same alert, already being handled |
| Team is in maintenance window | Suppress — log, optionally notify via Slack |
| Call cap exceeded for team/globally | Suppress — notify via fallback channel |
| Alert matches a suppression rule | Drop — explicitly configured to not call |

### Fingerprinting

A fingerprint is a stable string that uniquely identifies an alert instance:

```
fingerprint = alert.fingerprint  (provided by Alertmanager in the webhook payload)
```

Alertmanager computes the fingerprint as a hash of the full label set. Using it directly ensures deduplication is consistent with what Alertmanager considers the same alert instance. The `fingerprint` field is required on every inbound alert.

### Deduplication Window

When a fingerprint triggers a call, a dedup record is created with a TTL (e.g. 30 minutes). Any subsequent firing of the same fingerprint within that window is silently acknowledged (HTTP 200) and logged.

When the alert resolves, the dedup record is cleared, allowing a fresh call if the alert fires again after recovery.

### Flap Detection

If the same alert fires → resolves → fires again within a short window (e.g. 10 minutes), it is flagged as flapping. Flapping alerts are suppressed from calls and logged for human review.

---

## 7. Call Experience

### Message Design Principles

- **Short**: Under 30 seconds of speech.
- **Clear**: State team, alert name, and a brief description.
- **Actionable**: Tell the recipient what to do (acknowledge or ignore).

### Message Template

```
"This is an automated alert from [ORGANIZATION].

A critical alert has fired for team [TEAM NAME].

Alert: [ALERT NAME]
System: [STF / SYSTEM ID]
Description: [ALERT DESCRIPTION — max 1–2 sentences]

Press 1 to acknowledge this alert.
If you do not respond, we will try again in 3 minutes."
```

### DTMF Acknowledgement

- **Press 1**: Marks the incident as acknowledged. No further calls for this incident.
- **No response / press nothing**: Call ends. Retry is scheduled after the retry interval.
- **Optional — Press 9**: Escalate immediately (skip retry, go to next person in chain).

Twilio handles DTMF via a `<Gather>` TwiML verb. The result is posted back to call-center via a status webhook.

### Retry Message (on retry attempts)

```
"This is a follow-up alert for team [TEAM NAME].
Alert [ALERT NAME] is still active and has not been acknowledged.
This is attempt [N] of [MAX].
Press 1 to acknowledge."
```

---

## 8. Error Handling

### Unknown Team

If the `team` label in the alert does not match any known team in the config:

1. Log a warning with the full alert payload.
2. Route to a **global fallback** (e.g. platform team or on-call admin).
3. Include the unknown team name in the call message so the recipient can investigate.

Optionally: post to a Slack/Teams channel for visibility.

### No On-Call Person

If a team exists but has no current on-call assignment:

1. Log an error.
2. Attempt the team's fallback schedule.
3. If still empty, route to global fallback.
4. Never silently drop a critical alert — always leave an audit trail.

### Call Failure (Twilio Error)

If the voice provider returns an error (network issue, invalid number, account limit):

1. Log the error with full context.
2. Retry after a short delay (e.g. 1 minute).
3. After max retries, escalate via a non-voice fallback channel (Slack, email).
4. Emit a metric so the failure is visible in Grafana.

### Fallback Chain Summary

```
Primary on-call
  │ (no answer after N retries)
  ▼
Backup / secondary on-call
  │ (no answer after N retries)
  ▼
Team fallback schedule
  │ (empty or error)
  ▼
Global fallback (platform/admin team)
  │ (error / call fails)
  ▼
Non-voice channel (Slack / email / dead-letter queue)
```

### Idempotency

All webhook ingestion is idempotent. Duplicate deliveries from Grafana (which can happen due to retry logic) are detected via fingerprint and safely ignored.

---

## 9. Data Model

### Entities

```
┌─────────────────────────┐
│         Team            │
├─────────────────────────┤
│ id                      │
│ name                    │  ◄── matches alert.team label
│ display_name            │
│ call_cap_per_hour       │
└──────────┬──────────────┘
           │ 1
           │ has many
           ▼
┌─────────────────────────┐
│       TeamMember        │
├─────────────────────────┤
│ id                      │
│ team_id                 │
│ name                    │
│ phone                   │
│ role (DEVELOPER /       │
│       PRODUCT_OWNER /   │
│       MANAGER)          │
└──────────┬──────────────┘
           │ referenced by
           ▼
┌─────────────────────────┐
│      OnCallEntry        │
├─────────────────────────┤
│ id                      │
│ team_id                 │
│ team_member_id          │  ◄── FK to TeamMember
│ valid_from              │
│ valid_until (nullable)  │
└─────────────────────────┘

┌─────────────────────────┐
│       AlertEvent        │
├─────────────────────────┤
│ id                      │
│ fingerprint             │  ◄── from Alertmanager payload
│ alertname               │
│ team                    │
│ stf                     │
│ alert_description       │
│ status (firing/resolved)│
│ received_at             │
│ raw_payload             │
└────────────┬────────────┘
             │ 1
             │ triggers
             ▼ 0..1
┌─────────────────────────┐
│        Incident         │
├─────────────────────────┤
│ id                      │
│ alert_event_id          │
│ fingerprint             │
│ team_id                 │
│ status                  │
│   (open/ack/resolved)   │
│ opened_at               │
│ acknowledged_at         │
│ acknowledged_by         │
│ resolved_at             │
└────────────┬────────────┘
             │ 1
             │ has many
             ▼
┌─────────────────────────┐
│      CallAttempt        │
├─────────────────────────┤
│ id                      │
│ incident_id             │
│ target_phone            │
│ target_name             │
│ attempt_number          │
│ provider_call_id        │
│ status                  │
│   (initiated/answered/  │
│    no-answer/failed/ack)│
│ initiated_at            │
│ duration_seconds        │
│ acknowledged            │
└─────────────────────────┘

┌─────────────────────────┐
│  DeduplicationRecord    │  ← in-memory Java map (transient, reset on restart)
├─────────────────────────┤
│ key: fingerprint        │
│ value: incidentId + TTL │
│ window: configurable    │
└─────────────────────────┘

┌─────────────────────────┐
│    SuppressionRule      │
├─────────────────────────┤
│ id                      │
│ team_id (nullable)      │
│ alertname_pattern       │
│ stf_pattern             │
│ reason                  │
│ valid_from              │
│ valid_until             │  ◄── for maintenance windows
└─────────────────────────┘
```

### Key Relationships

- One **Team** has many **TeamMembers** (the roster) and many **OnCallEntries** (the schedule).
- Each **OnCallEntry** references exactly one **TeamMember** — phone and name are resolved at call time.
- One **AlertEvent** may create one **Incident** (if not deduplicated/suppressed).
- One **Incident** has many **CallAttempts** (one per retry + escalation step).
- **DeduplicationRecord** is keyed by fingerprint with a TTL — prevents re-firing within the cooldown window.
- **SuppressionRule** can be global (no team_id) or team-scoped, and time-bounded for maintenance windows.

---

## 10. Extensions and Roadmap

### Escalation Chains

Define multi-level escalation per team:

```
Level 1: On-call engineer       (wait 5 min after first unanswered call)
Level 2: Team lead              (wait 5 more minutes)
Level 3: Engineering manager    (immediately after level 2 timeout)
Level 4: Global fallback
```

Each level is a separate entry in the escalation config. The Call Dispatcher walks the chain when retries at one level are exhausted.

### Retry Strategy

- Configurable per team (retry count, interval).
- Exponential or fixed interval.
- Different retry strategies for different severities.

### Rotation Schedules

- Define weekly/daily rotations in config.
- The `OnCallSchedule` entity already supports time-bounded entries.
- A background job evaluates who is on-call at any point in time.
- Override mechanism: anyone can mark themselves as on-call for a period (vacation swap).

### Slack / Teams Integration

A parallel notification channel that supplements (never replaces) voice calls:

- Post alert summary to team Slack channel on every call attempt.
- Post acknowledgement and resolution events.
- Allow `/ack [incident-id]` slash command as an alternative to DTMF.

### Multi-Region / High Availability

| Concern | Approach |
|---|---|
| **Single point of failure** | Deploy at least 2 instances behind a load balancer. Use shared Redis for dedup/state. |
| **Database availability** | Use a managed, replicated database (e.g. Postgres with read replica). |
| **Twilio failover** | Twilio is globally distributed and handles its own availability. Consider a secondary voice provider (Vonage, Sinch) for fallback. |
| **Webhook delivery** | Grafana retries webhooks on failure. Idempotent ingestion handles duplicates safely. |
| **Alertmanager HA** | If using Alertmanager, run it in HA mode (cluster mode) to prevent missed alerts. |

### Additional Integrations

- **PagerDuty schedule import** — import existing rotation schedules to avoid migration friction.
- **iCal schedule source** — read on-call assignments from Google Calendar or Outlook.
- **Audit log export** — ship call history to Loki for long-term retention and compliance.
- **Cost dashboard** — Grafana dashboard showing call volume, costs, suppression rates by team.

---

## 11. Trade-offs

### When Call-Center Makes Sense

| Scenario | Fits call-center |
|---|---|
| 500–1000 users but only a handful on-call | Yes — avoid per-seat pricing |
| Self-hosted Grafana LGTM already in place | Yes — natural webhook integration |
| Team-owned on-call with simple rotations | Yes — model fits the use case |
| Cost predictability is a priority | Yes — full control over call volume |
| Engineering capacity to maintain a service | Yes — modest operational burden |

### When a Managed Product Makes More Sense

| Scenario | Consider managed (Grafana IRM, Opsgenie, PagerDuty) |
|---|---|
| Complex multi-level escalations out of the box | Managed products handle this without custom code |
| Mobile app with push/in-app acknowledgement | Native apps are expensive to build |
| Per-user on-call scheduling UI | Admin interfaces take significant effort to build |
| Compliance requirements (audit, SLA reporting) | Managed products have these built in |
| Small team, willing to pay per-seat price | Simpler to operate, faster to onboard |

### What You Give Up Without a Managed Product

| Feature | Effort to self-build |
|---|---|
| On-call scheduling UI | Medium — needs a frontend |
| Mobile push notifications | High — requires app development |
| Shift reminders and handover emails | Low — simple scheduled jobs |
| SLA / MTTA / MTTR reporting | Medium — data is available, needs dashboards |
| SSO / LDAP integration for users | Medium — depends on existing identity infrastructure |
| Public status page | High — separate product |

### Cost Comparison (Illustrative)

| Solution | Pricing model | Est. monthly cost (50 users) |
|---|---|---|
| Grafana IRM | Per user/month | ~$500–1000 |
| Opsgenie (Essentials) | Per user/month | ~$250–500 |
| PagerDuty (Business) | Per user/month | ~$750–1500 |
| call-center (self-hosted) | Compute + Twilio per call | ~$20–100 (infra) + call costs |

Self-hosted wins on cost at scale but requires engineering investment. The break-even point depends on team size, call volume, and internal engineering capacity.

### Summary Recommendation

Use **call-center** when:
- You have a self-hosted LGTM stack.
- On-call scope is limited (few concurrent on-call engineers).
- You want predictable, low costs.
- You are willing to own and operate the service.

Use a **managed product** when:
- You need rich scheduling, mobile apps, and reporting without building them.
- Your organization is willing to pay per-user pricing for operational simplicity.
- On-call management complexity exceeds what a simple model can handle.

---

*Document version: 1.0 — 2026-03-28*
