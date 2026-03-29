# Call-Center Technical Design

> Technical design for the call-center service — Java 21 / Quarkus, structured as a hexagonal (ports and adapters) architecture.
> Builds on the [Architecture Document](architecture.md).
> API contract: [openapi.yaml](openapi.yaml)

---

## Table of Contents

1. [Technology Stack](#1-technology-stack)
2. [Hexagonal Structure](#2-hexagonal-structure)
3. [Domain Model](#3-domain-model)
4. [Use Cases and Ports](#4-use-cases-and-ports)
5. [Application Services](#5-application-services)
6. [Adapters](#6-adapters)
7. [Database Schema](#7-database-schema)
8. [Configuration](#8-configuration)
9. [Sequence Diagrams](#9-sequence-diagrams)
10. [Security Design](#10-security-design)
11. [Testing Strategy](#11-testing-strategy)
12. [Architecture Enforcement](#12-architecture-enforcement)

---

## 1. Technology Stack

| Layer | Choice | Rationale |
|---|---|---|
| Runtime | Java 21 (virtual threads) | Loom virtual threads allow blocking Twilio SDK calls without reactive complexity |
| Framework | Quarkus 3.x | Fast startup, native build support, good REST/ORM/Redis extensions |
| REST | RESTEasy Reactive + SmallRye OpenAPI | Non-blocking HTTP; OpenAPI spec auto-generated from annotations |
| ORM | Hibernate ORM with Panache | JPA adapters only — never in the domain model |
| Database | H2 embedded (dev/test), PostgreSQL 15+ (kind/prod) | H2 needs no Docker; same Flyway migrations run on both; PostgreSQL for production |
| State (dedup/rate-limit) | In-memory Java maps (transient) | Reset on restart is acceptable; no external dependency required |
| Scheduling | In-memory ScheduledExecutorService (virtual threads) | Lightweight; retries reset on restart which is acceptable for the current use case |
| Voice provider | Twilio REST API (Twilio Java SDK) | Placed behind a `VoiceCallPort` — swappable |
| API documentation | OpenAPI 3.0 / Swagger UI | Spec at `doc/openapi.yaml`; live UI via `quarkus-smallrye-openapi` |
| Build | Gradle Groovy multi-project | Module boundaries enforced at build time |
| Config | MicroProfile Config | 12-factor, env-var overridable |

### Java 21 and Virtual Threads

Annotate REST resources and application services with `@RunOnVirtualThread`. This allows all blocking calls (DB, Redis, Twilio SDK) to be written imperatively without reactive chains, while remaining non-blocking at the Quarkus event-loop level.

### Swagger UI

In development (`quarkus.swagger-ui.always-include=true`), Swagger UI is available at `/q/swagger-ui`. In production it is disabled. The OpenAPI spec is also served at `/q/openapi`.

The canonical spec is `doc/openapi.yaml`. Quarkus JAX-RS annotations (`@Operation`, `@APIResponse`, `@Schema`) are used to keep the live spec in sync, with `doc/openapi.yaml` as the authoritative contract for review and code generation.

---

## 2. Hexagonal Structure

### Gradle Sub-projects

```
call-center/
├── model/          Domain entities and value objects — zero framework dependencies
├── application/    Input ports, output ports, application services
├── adapter/        All primary and secondary adapters (REST, JPA, Redis, Twilio)
└── bootstrap/      Quarkus wiring, startup, DI configuration
```

### Package Layout

```
dk.sgc.callcenter.

  model/
    alert/
      Alert                   Value object (normalized inbound alert)
      AlertFingerprint        Value object (fingerprint from Alertmanager payload)
      AlertStatus             Enum: FIRING, RESOLVED
    incident/
      Incident                Domain aggregate
      IncidentStatus          Enum: OPEN, ACKNOWLEDGED, RESOLVED
      CallAttempt             Domain object (part of Incident aggregate)
      CallOutcome             Enum: ANSWERED, NO_ANSWER, BUSY, FAILED, ACKNOWLEDGED
    oncall/
      OnCallEntry             Value object (name + phone, time-bounded)
      Team                    Domain object
    suppression/
      SuppressionRule         Domain object

  application/
    port/
      in/
        ProcessAlertUseCase         interface
        AcknowledgeIncidentUseCase  interface
        EscalateIncidentUseCase     interface
        ManageTeamUseCase           interface
        ManageOnCallUseCase         interface
        ManageSuppressionUseCase    interface
        QueryIncidentsQuery         interface
      out/
        persistence/
          AlertEventStore          interface
          IncidentStore            interface
          TeamStore                interface
          SuppressionRuleStore     interface
        state/
          DedupPort                interface
          RateLimitPort            interface
        call/
          VoiceCallPort            interface
        scheduling/
          RetrySchedulerPort       interface
    service/
      ProcessAlertService          implements ProcessAlertUseCase
      AcknowledgeIncidentService   implements AcknowledgeIncidentUseCase
      EscalateIncidentService      implements EscalateIncidentUseCase
      CallOrchestrationService     orchestrates VoiceCallPort + RetrySchedulerPort
      OnCallResolverService        resolves Team → current OnCallEntry
      SuppressionCheckService      applies SuppressionRule logic (pure, no I/O)
      TeamManagementService        implements ManageTeamUseCase + ManageOnCallUseCase
      SuppressionManagementService implements ManageSuppressionUseCase
      IncidentQueryService         implements QueryIncidentsQuery

  adapter/
    in/
      rest/
        webhook/
          GrafanaWebhookResource    @POST /webhook/grafana
          GrafanaWebhookAuthFilter  validates shared secret
          GrafanaPayload            request DTO
          GrafanaAlertMapper        DTO → domain Alert
        callback/
          TwilioCallbackResource    @POST /callback/twilio
          TwilioCallbackValidator   validates Twilio signature
        admin/
          TeamAdminResource
          OnCallAdminResource
          IncidentAdminResource
          SuppressionAdminResource
          dto/                      admin request/response DTOs + mappers
    out/
      persistence/
        jpa/
          entity/
            AlertEventEntity        JPA entity (never leaves adapter)
            IncidentEntity
            CallAttemptEntity
            TeamEntity
            OnCallEntryEntity
            SuppressionRuleEntity
          AlertEventJpaAdapter      implements AlertEventStore
          IncidentJpaAdapter        implements IncidentStore
          TeamJpaAdapter            implements TeamStore
          SuppressionRuleJpaAdapter implements SuppressionRuleStore
          mapper/
            IncidentMapper          JPA entity ↔ domain object
            TeamMapper
            SuppressionRuleMapper
      state/
        InMemoryDedupAdapter        implements DedupPort
        InMemoryRateLimitAdapter    implements RateLimitPort
      call/
        MockVoiceCallAdapter        implements VoiceCallPort  (v0.x — logs call, returns fake SID)
        TwilioVoiceAdapter          implements VoiceCallPort  (v0.3+)
        TwimlBuilder                builds TwiML XML
      scheduling/
        InMemoryRetrySchedulerAdapter  implements RetrySchedulerPort

  bootstrap/
    CallCenterApplication           Quarkus entry point
    ServiceConfig                   CDI producer wiring
```

### Dependency Rules

```
model          ← no external dependencies
application    ← depends on model only
adapter        ← depends on application.port.* and model
bootstrap      ← depends on all modules (wires them together)
```

No framework annotations (`@Entity`, `@Path`, `@Inject`) in `model` or `application`. All framework concerns live in `adapter` and `bootstrap`.

---

## 3. Domain Model

### Alert (value object)

Represents a normalized, inbound Grafana alert. Immutable once created.

```
Alert
  fingerprint:  AlertFingerprint
  alertName:    String
  team:         String
  stf:          String
  description:  String
  status:       AlertStatus      (FIRING | RESOLVED)
  receivedAt:   Instant
  rawPayload:   String           (JSON string — opaque to domain logic)
```

### AlertFingerprint (value object)

```
AlertFingerprint
  value: String                  (fingerprint string from Alertmanager)

  static from(value: String): AlertFingerprint   — validates non-blank
  equals() / hashCode()
```

### Incident (aggregate root)

```
Incident
  id:              UUID
  fingerprint:     AlertFingerprint
  teamName:        String
  alertName:       String
  stf:             String
  description:     String
  status:          IncidentStatus
  openedAt:        Instant
  acknowledgedAt:  Instant?
  acknowledgedBy:  String?        (phone number or "manual")
  resolvedAt:      Instant?
  attempts:        List<CallAttempt>

  acknowledge(by: String): void   enforces OPEN → ACKNOWLEDGED
  resolve(): void                 enforces OPEN|ACKNOWLEDGED → RESOLVED
  recordAttempt(attempt): void
  nextAttemptNumber(): int
```

### TeamMember (value object)

```
TeamMember
  id:    UUID
  name:  String
  phone: String
  role:  MemberRole
```

### MemberRole (enum)

```
DEVELOPER      — software engineer; primary on-call candidate
PRODUCT_OWNER  — product owner; escalation target for business-critical incidents
MANAGER        — engineering manager; last-resort escalation
```

### Team (domain object)

```
Team
  id:               UUID
  name:             String              (matches alert label `team`)
  displayName:      String
  callCapPerHour:   int
  members:          List<TeamMember>    (the roster)
  scheduleEntries:  List<OnCallEntry>   (the time-bounded schedule)

  currentOnCall(at: Instant): Optional<OnCallEntry>
  addMember(member: TeamMember): void
  removeMember(memberId: UUID): void
  findMember(memberId: UUID): Optional<TeamMember>
```

`currentOnCall()` is pure domain logic — selects the valid entry for the given instant. No repository access.

### OnCallEntry (value object)

```
OnCallEntry
  id:         UUID
  member:     TeamMember          (resolved from the team's roster at creation time)
  validFrom:  Instant
  validUntil: Instant?            (null = indefinite)

  isActiveAt(instant: Instant): boolean
```

### SuppressionRule (domain object)

```
SuppressionRule
  id:                UUID
  teamName:          String?      (null = global)
  alertNamePattern:  String       (regex)
  stfPattern:        String?      (regex or null = any)
  reason:            String?
  validFrom:         Instant
  validUntil:        Instant?

  matches(alert: Alert, at: Instant): boolean
```

---

## 4. Use Cases and Ports

### Input Ports

```java
interface ProcessAlertUseCase {
    void process(Alert alert);
}

interface AcknowledgeIncidentUseCase {
    void acknowledge(UUID incidentId, String acknowledgedBy);
}

interface EscalateIncidentUseCase {
    void escalate(UUID incidentId);
}

interface ManageTeamUseCase {
    Team createTeam(CreateTeamCommand cmd);
    Team updateTeam(UUID id, UpdateTeamCommand cmd);
    void deleteTeam(UUID id);
    Team getTeam(UUID id);
    List<Team> listTeams();

    // Member roster management
    TeamMember       addMember(UUID teamId, AddMemberCommand cmd);
    void             removeMember(UUID teamId, UUID memberId);
    List<TeamMember> listMembers(UUID teamId);
}

interface ManageOnCallUseCase {
    // memberId must reference an existing TeamMember in the team's roster
    void setOnCall(UUID teamId, UUID memberId, Instant validFrom, Instant validUntil);
    List<OnCallEntry> getSchedule(UUID teamId);
    void removeScheduleEntry(UUID teamId, UUID entryId);
}

interface ManageSuppressionUseCase {
    SuppressionRule createRule(CreateSuppressionCommand cmd);
    void deleteRule(UUID id);
    List<SuppressionRule> listRules();
}

interface QueryIncidentsQuery {
    Page<Incident> list(IncidentFilter filter, PageRequest page);
    Incident getById(UUID id);
}
```

### Output Ports — Persistence

```java
interface AlertEventStore {
    void save(Alert alert);
}

interface IncidentStore {
    Optional<Incident> findActiveByFingerprint(AlertFingerprint fp);
    Incident save(Incident incident);
    Optional<Incident> findById(UUID id);
    Page<Incident> findAll(IncidentFilter filter, PageRequest page);
    void update(Incident incident);
}

interface TeamStore {
    Optional<Team> findByName(String teamName);
    Optional<Team> findById(UUID id);
    List<Team> findAll();
    Team save(Team team);
    void delete(UUID id);
}

interface SuppressionRuleStore {
    List<SuppressionRule> findActiveAt(Instant at);
    SuppressionRule save(SuppressionRule rule);
    void delete(UUID id);
    List<SuppressionRule> findAll();
}
```

### Output Ports — State

```java
interface DedupPort {
    boolean isActive(AlertFingerprint fp);
    void markActive(AlertFingerprint fp, UUID incidentId, Duration ttl);
    void clear(AlertFingerprint fp);
}

interface RateLimitPort {
    boolean isWithinLimit(String teamName, int cap);
    void increment(String teamName);
    boolean isGlobalWithinLimit(int globalCap);
    void incrementGlobal();
}
```

### Output Ports — Voice and Scheduling

```java
interface VoiceCallPort {
    CallInitResult initiateCall(CallRequest request);
    // CallRequest: targetPhone, messageText, callbackUrl, timeoutSeconds
    // CallInitResult: providerCallId or error
}

interface RetrySchedulerPort {
    void scheduleRetry(UUID incidentId, UUID attemptId, Duration delay);
    void cancelRetry(UUID incidentId);
}
```

---

## 5. Application Services

### ProcessAlertService

The central orchestrator. All decision logic lives here.

```
1.  Save AlertEvent via AlertEventStore (immutable audit log)
2.  If status == RESOLVED → resolve open incident if exists; return
3.  DedupPort.isActive(fingerprint)          → if active, skip
4.  SuppressionCheckService.isSuppressed()   → if suppressed, skip
5.  RateLimitPort.isWithinLimit(team, cap)   → if exceeded, skip
6.  RateLimitPort.isGlobalWithinLimit(cap)   → if exceeded, skip
7.  TeamStore.findByName(team) + team.currentOnCall(now)
8.  If no on-call → OnCallResolverService fallback chain
9.  IncidentStore.save(new Incident)
10. DedupPort.markActive(fingerprint, incidentId, window)
11. RateLimitPort.increment(team) + incrementGlobal()
12. CallOrchestrationService.initiateCall(incident, onCallEntry)
```

### SuppressionCheckService

Pure function — no I/O. Receives rules as a parameter (fetched by caller).

```
isSuppressed(alert: Alert, at: Instant, rules: List<SuppressionRule>): boolean
  → rules.stream().anyMatch(r -> r.matches(alert, at))
```

### CallOrchestrationService

Drives the call lifecycle and retry loop.

```
initiateCall(incident, onCallEntry):
  1. Build CallRequest
  2. VoiceCallPort.initiateCall(request) → providerCallId
  3. incident.recordAttempt(new CallAttempt(status=INITIATED))
  4. IncidentStore.update(incident)

handleOutcome(attemptId, outcome, dtmf):
  1. Load Incident
  2. Update CallAttempt outcome
  3. If ACKNOWLEDGED → AcknowledgeIncidentService.acknowledge()   // call service directly, not the input port
  4. If NO_ANSWER or FAILED:
       a. attempts < maxRetries → RetrySchedulerPort.scheduleRetry()
       b. maxRetries reached    → EscalateIncidentUseCase.escalate()
  5. IncidentStore.update(incident)
```

---

## 6. Adapters

### Primary — GrafanaWebhookResource

Thin HTTP entry point. No business logic.

- Validates `X-Grafana-Webhook-Secret` via `GrafanaWebhookAuthFilter`
- Maps `GrafanaPayload` DTO → `Alert` domain objects via `GrafanaAlertMapper` (uses `fingerprint` field from payload directly via `AlertFingerprint.from()`)
- Calls `processAlertUseCase.process(alert)` per alert
- Always returns `200 OK` for authenticated requests (prevents Grafana retries)

### Primary — TwilioCallbackResource

Thin Twilio callback handler. No business logic.

- Validates `X-Twilio-Signature` via `TwilioCallbackValidator`
- Routes `Digits=1` → `AcknowledgeIncidentUseCase`
- Routes `Digits=9` → `EscalateIncidentUseCase`
- Routes no-answer/failed → `CallOrchestrationService.handleOutcome()`
- Returns `200` with empty `<Response/>`

### Primary — Admin Resources

One thin resource class per use-case group. Each resource maps DTO → command → use case → response DTO.

### Secondary — JPA Adapters

JPA entity classes (`adapter.out.persistence.jpa.entity`) never leave the adapter. Mappers convert between JPA entities and domain objects.

```
IncidentJpaAdapter implements IncidentStore
  findActiveByFingerprint → JPQL on IncidentEntity where status != RESOLVED
  save / update           → persist IncidentEntity
  Mapping via IncidentMapper.toDomain() / toEntity()
```

Rule: `@Entity`, `@Column`, `@ManyToOne` appear only in `adapter.out.persistence.jpa.entity.*`.

### Secondary — Redis Adapters

```
RedisDedupAdapter implements DedupPort
  isActive(fp)       → GET  dedup:{fp}
  markActive(fp)     → SET  dedup:{fp} {incidentId}  EX {ttl}
  clear(fp)          → DEL  dedup:{fp}

RedisRateLimitAdapter implements RateLimitPort
  increment(team)    → INCR ratelimit:team:{team}:{hour}
                         EXPIRE key 3600 if count == 1
  isWithinLimit()    → GET  ratelimit:team:{team}:{hour}  < cap
```

`{hour}` = `epochSeconds / 3600` — hour-aligned window.

### Secondary — TwilioVoiceAdapter

```
TwilioVoiceAdapter implements VoiceCallPort
  initiateCall(request):
    twiml = TwimlBuilder.build(request.messageText, request.callbackUrl)
    call  = Call.creator(targetPhone, fromNumber, twiml)
                .setTimeout(...)
                .setStatusCallback(callbackUri)
                .create()
    return CallInitResult(call.getSid())
```

`TwimlBuilder` builds TwiML XML — infrastructure detail, stays in adapter.

**TwiML structure:**

```xml
<Response>
  <Say voice="Polly.Joanna" language="en-US">
    This is an automated alert for team {team}.
    Alert: {alertName}. System: {stf}.
    {description}
    Press 1 to acknowledge. Press 9 to escalate immediately.
    No response will trigger a retry in {interval} minutes.
  </Say>
  <Gather numDigits="1"
          action="/callback/twilio?incident={id}&amp;attempt={id}"
          timeout="15"/>
  <Say>No input received. We will try again shortly.</Say>
</Response>
```

### Secondary — QuartzRetryAdapter

```
QuartzRetryAdapter implements RetrySchedulerPort
  scheduleRetry(incidentId, attemptId, delay):
    trigger = TriggerBuilder.newTrigger()
        .startAt(now + delay)
        .build()
    scheduler.scheduleJob(RetryCallJob, trigger,
        { incidentId, attemptId })

  cancelRetry(incidentId):
    scheduler.deleteJob("retry-" + incidentId)
```

`RetryCallJob` calls `CallOrchestrationService` via the input port when triggered.

---

## 7. Database Schema

JPA entities and schema live entirely in the adapter layer. Flyway migrations are the source of truth.

```sql
-- V1__initial_schema.sql

CREATE TABLE team (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name              VARCHAR(100) NOT NULL UNIQUE,
    display_name      VARCHAR(200) NOT NULL,
    call_cap_per_hour INT NOT NULL DEFAULT 5,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE team_member (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_id    UUID NOT NULL REFERENCES team(id) ON DELETE CASCADE,
    name       VARCHAR(200) NOT NULL,
    phone      VARCHAR(30)  NOT NULL,
    role       VARCHAR(30)  NOT NULL,   -- DEVELOPER | PRODUCT_OWNER | MANAGER
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_team_member_team_id ON team_member(team_id);

CREATE TABLE on_call_entry (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_id        UUID NOT NULL REFERENCES team(id) ON DELETE CASCADE,
    team_member_id UUID NOT NULL REFERENCES team_member(id) ON DELETE CASCADE,
    valid_from     TIMESTAMPTZ NOT NULL,
    valid_until    TIMESTAMPTZ,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE alert_event (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fingerprint VARCHAR(64) NOT NULL,
    alert_name  VARCHAR(200) NOT NULL,
    team        VARCHAR(100) NOT NULL,
    stf         VARCHAR(200),
    description TEXT,
    status      VARCHAR(20) NOT NULL,
    raw_payload JSONB NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_alert_event_fingerprint ON alert_event(fingerprint);

CREATE TABLE incident (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    fingerprint      VARCHAR(64) NOT NULL UNIQUE,
    alert_name       VARCHAR(200) NOT NULL,
    team_name        VARCHAR(100) NOT NULL,
    stf              VARCHAR(200),
    description      TEXT,
    status           VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    opened_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    acknowledged_at  TIMESTAMPTZ,
    acknowledged_by  VARCHAR(200),
    resolved_at      TIMESTAMPTZ
);
CREATE INDEX idx_incident_status    ON incident(status);
CREATE INDEX idx_incident_team_name ON incident(team_name);

CREATE TABLE call_attempt (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id      UUID NOT NULL REFERENCES incident(id) ON DELETE CASCADE,
    attempt_number   INT NOT NULL,
    target_phone     VARCHAR(30) NOT NULL,
    target_name      VARCHAR(200),
    provider_call_id VARCHAR(100),
    outcome          VARCHAR(20) NOT NULL DEFAULT 'INITIATED',
    initiated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    ended_at         TIMESTAMPTZ,
    duration_seconds INT,
    dtmf_response    VARCHAR(10),
    error_message    TEXT
);
CREATE INDEX idx_call_attempt_incident_id      ON call_attempt(incident_id);
CREATE INDEX idx_call_attempt_provider_call_id ON call_attempt(provider_call_id);

CREATE TABLE suppression_rule (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    team_name           VARCHAR(100),
    alert_name_pattern  VARCHAR(200) NOT NULL DEFAULT '.*',
    stf_pattern         VARCHAR(200),
    reason              TEXT,
    valid_from          TIMESTAMPTZ NOT NULL DEFAULT now(),
    valid_until         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
```

---

## 8. Configuration

```properties
# application.properties

quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=${DB_USER:callcenter}
quarkus.datasource.password=${DB_PASSWORD}
quarkus.datasource.jdbc.url=${DB_URL:jdbc:postgresql://localhost:5432/callcenter}
quarkus.hibernate-orm.database.generation=none
quarkus.flyway.migrate-at-start=true

quarkus.redis.hosts=${REDIS_URL:redis://localhost:6379}

callcenter.webhook.secret=${WEBHOOK_SECRET}

callcenter.twilio.account-sid=${TWILIO_ACCOUNT_SID}
callcenter.twilio.auth-token=${TWILIO_AUTH_TOKEN}
callcenter.twilio.from-number=${TWILIO_FROM_NUMBER}
callcenter.twilio.callback-url=${TWILIO_CALLBACK_URL}

callcenter.call.max-retries=3
callcenter.call.retry-interval-seconds=180
callcenter.call.timeout-seconds=30

callcenter.dedup.window-minutes=30
callcenter.dedup.flap-window-minutes=10

callcenter.ratelimit.global-cap-per-hour=50
callcenter.ratelimit.default-team-cap-per-hour=5

callcenter.admin.api-key=${ADMIN_API_KEY}

# Swagger UI — enabled in dev only
quarkus.swagger-ui.always-include=false
quarkus.smallrye-openapi.path=/q/openapi
```

`AppConfig` (`@ConfigMapping`) lives in `bootstrap` — injected into adapters, never into `model` or `application.service`.

---

## 9. Sequence Diagrams

### Alert Fires → Call Acknowledged

```
Grafana    GrafanaWebhookResource    ProcessAlertService       CallOrchestrationService   Twilio
  │                │                        │                           │                    │
  │─ POST ────────▶│                        │                           │                    │
  │                │─ process(alert) ──────▶│                           │                    │
  │                │                        │ AlertEventStore.save()    │                    │
  │                │                        │ DedupPort.isActive → no   │                    │
  │                │                        │ suppression check  → no   │                    │
  │                │                        │ rateLimit check    → ok   │                    │
  │                │                        │ TeamStore + currentOnCall │                    │
  │                │                        │ IncidentStore.save()      │                    │
  │                │                        │ DedupPort.markActive()    │                    │
  │                │                        │─ initiateCall() ─────────▶│                   │
  │                │                        │                           │─ VoiceCallPort ───▶│
  │◀─ 200 OK ──────│                        │                           │                    │
  │                │                        │                           │                    │
  [on-call presses 1]                       │                           │                    │
  │         TwilioCallbackResource◀─────────────────── POST /callback/twilio ────────────────│
  │                │                        │                           │                    │
  │         TwilioCallbackResource─ acknowledge() ───────────────────▶ │                    │
  │                │                        │◀─ AcknowledgeUseCase ─────│                   │
  │                │                        │ incident.acknowledge()    │                    │
  │                │                        │ IncidentStore.update()    │                    │
  │                │                        │ RetrySchedulerPort.cancel │                    │
```

### No Answer → Retry → Escalate

```
QuartzRetryAdapter   CallOrchestrationService   RetrySchedulerPort   EscalateIncidentUseCase
      │                       │                        │                       │
[trigger fires]               │                        │                       │
      │─ handleOutcome(NO_ANSWER) ──────────────────▶  │                       │
      │                       │ attempts < maxRetries? │                       │
      │                       │─ scheduleRetry(+3min) ▶│                       │
      │                       │                        │                       │
[3 min later]                 │                        │                       │
      │─ initiateCall(attempt+1) ──────────────────▶   │                       │
      │                       │                        │                       │
[maxRetries reached]          │                        │                       │
      │─ handleOutcome(NO_ANSWER) ──────────────────▶  │                       │
      │                       │─ escalate() ──────────────────────────────────▶│
```

---

## 10. Security Design

| Concern | Approach |
|---|---|
| Webhook auth | `X-Grafana-Webhook-Secret`; constant-time comparison in `GrafanaWebhookAuthFilter` |
| Twilio callback auth | `X-Twilio-Signature` validated via Twilio SDK `RequestValidator` |
| Admin API | Static bearer token v1; OIDC via `quarkus-oidc` v2 |
| Phone numbers | Masked in all log output; not exposed in incident list responses |
| Network | TLS termination at reverse proxy; admin API internal-only |
| Swagger UI | Disabled in production (`quarkus.swagger-ui.always-include=false`) |

---

## 11. Testing Strategy

| Scope | What | Framework |
|---|---|---|
| Domain objects | `Incident.acknowledge()`, `SuppressionRule.matches()`, `Team.currentOnCall()` | Plain JUnit 5 — no Quarkus |
| Application services | `ProcessAlertService` logic with all ports mocked | JUnit 5 + Mockito |
| JPA adapters | `IncidentJpaAdapter`, `TeamJpaAdapter` | `@QuarkusTest` + Testcontainers PostgreSQL |
| Redis adapters | `RedisDedupAdapter`, `RedisRateLimitAdapter` | `@QuarkusTest` + Testcontainers Redis |
| Twilio adapter | `TwilioVoiceAdapter` | WireMock against Twilio API |
| REST endpoints | Webhook, admin, callback endpoints | `@QuarkusTest` + RestAssured |
| End-to-end | Alert fires → incident created → call dispatched | `@QuarkusTest` + Testcontainers + WireMock |

Application service tests mock all output ports — no DB, Redis, or Twilio required.

---

## 12. Architecture Enforcement

ArchUnit rules in a dedicated `architecture-test` Gradle sub-project:

```java
// Dependencies point inward
noClasses().that().resideInAPackage("..model..")
    .should().dependOnClassesThat()
    .resideInAnyPackage("..application..", "..adapter..", "..bootstrap..");

noClasses().that().resideInAPackage("..application..")
    .should().dependOnClassesThat()
    .resideInAnyPackage("..adapter..", "..bootstrap..");

// No framework annotations in model
noClasses().that().resideInAPackage("..model..")
    .should().beAnnotatedWith(Entity.class)
    .orShould().beAnnotatedWith(Path.class);

// Adapters call ports, not services directly
noClasses().that().resideInAPackage("..adapter.in..")
    .should().dependOnClassesThat()
    .resideInAPackage("..application.service..");
```

Gradle sub-project dependency alignment:
- `model`: no external dependencies
- `application`: depends on `model` only
- `adapter`: depends on `application` + `model`; owns Quarkus/Hibernate/Redis/Twilio dependencies
- `bootstrap`: depends on all; applies `io.quarkus` Gradle plugin

---

*Document version: 1.0 — 2026-03-28*
