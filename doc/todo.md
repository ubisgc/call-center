# Call-Center — Developer TODO List

> Deliveries are incremental. Each version is a working, runnable application.
> Domain: `dk.sgc.callcenter`
> Design reference: [design.md](design.md) · [openapi.yaml](openapi.yaml) · [architecture.md](architecture.md)
>
> **Skill hints** — invoke these in Claude Code as you work:
> - `/quarkus` — Quarkus-specific guidance (extensions, CDI, config, native)
> - `/hexagonal-architecture-skill` — check layer boundaries and port design
> - `/clean-code` — naming, functions, error handling review
> - `/code-simplicity-reviewer` — run after completing each feature block
> - `/framework-docs-researcher` — look up Quarkus extension docs on demand

---

## v0.1 — Skeleton: API + In-Memory Backends

**Goal:** A fully runnable Quarkus application that accepts Grafana webhooks, applies all decision logic, exposes the complete admin API, and serves Swagger UI — backed entirely by in-memory adapters (no database, no Redis, no Twilio calls).

Twilio calls are mocked: the mock logs the call request and returns a fake `CallSid`.
Persistence is in-memory: data lives only for the lifetime of the process.

This version lets the team validate routing logic, API contracts, and the hexagonal structure before any infrastructure is involved.

---

### 1. Project Scaffold

- [ ] Create Gradle Groovy multi-project build with 4 sub-projects:
  - `call-center-model`
  - `call-center-application`
  - `call-center-adapter`
  - `call-center-bootstrap`
- [ ] Add root `settings.gradle` including all sub-projects
- [ ] Add root `build.gradle` with shared dependency versions via `allprojects` or `subprojects` block
- [ ] Apply Quarkus Gradle plugin (`io.quarkus`) in `call-center-bootstrap/build.gradle` only
- [ ] Set base package `dk.sgc.callcenter` across all sub-projects
- [ ] Add `.gitignore` for Gradle build dirs and IDE files
- [ ] Verify `./gradlew quarkusDev` starts cleanly from the root

> `/quarkus` for Gradle plugin version and Quarkus platform BOM in `build.gradle`

---

### 2. Domain Model (`call-center-model`)

No framework dependencies. Plain Java 21 records and classes.

- [ ] `alert/Alert.java` — immutable record: `fingerprint`, `alertName`, `team`, `stf`, `description`, `status`, `receivedAt`, `rawPayload`
- [ ] `alert/AlertFingerprint.java` — value object; `static of(alertName, team, stf)` computes SHA-256 hex
- [ ] `alert/AlertStatus.java` — enum: `FIRING`, `RESOLVED`
- [ ] `incident/Incident.java` — aggregate with `acknowledge(by)`, `resolve()`, `recordAttempt()`, `nextAttemptNumber()`
- [ ] `incident/IncidentStatus.java` — enum: `OPEN`, `ACKNOWLEDGED`, `RESOLVED`
- [ ] `incident/CallAttempt.java` — value object inside Incident aggregate
- [ ] `incident/CallOutcome.java` — enum: `INITIATED`, `ANSWERED`, `NO_ANSWER`, `BUSY`, `FAILED`, `ACKNOWLEDGED`, `ESCALATED`
- [ ] `oncall/OnCallEntry.java` — value object; `isActiveAt(Instant)` method
- [ ] `oncall/Team.java` — domain object; `currentOnCall(Instant): Optional<OnCallEntry>`
- [ ] `suppression/SuppressionRule.java` — domain object; `matches(Alert, Instant): boolean`

> `/hexagonal-architecture-skill` — no `@Entity`, `@Inject`, or framework annotations allowed here
> `/clean-code` — use domain language for names; keep invariants inside domain objects

---

### 3. Application Ports (`call-center-application`)

- [ ] **Input ports** in `application/port/in/`:
  - [ ] `ProcessAlertUseCase`
  - [ ] `AcknowledgeIncidentUseCase`
  - [ ] `EscalateIncidentUseCase`
  - [ ] `ManageTeamUseCase`
  - [ ] `ManageOnCallUseCase`
  - [ ] `ManageSuppressionUseCase`
  - [ ] `QueryIncidentsQuery`

- [ ] **Output ports** in `application/port/out/`:
  - [ ] `persistence/AlertEventStore`
  - [ ] `persistence/IncidentStore`
  - [ ] `persistence/TeamStore`
  - [ ] `persistence/SuppressionRuleStore`
  - [ ] `state/DedupPort`
  - [ ] `state/RateLimitPort`
  - [ ] `call/VoiceCallPort` — `initiateCall(CallRequest): CallInitResult`
  - [ ] `scheduling/RetrySchedulerPort`

- [ ] **Command/query objects** (not DTOs — these are application-layer types):
  - [ ] `CreateTeamCommand`, `UpdateTeamCommand`
  - [ ] `CreateSuppressionCommand`
  - [ ] `IncidentFilter`, `PageRequest`, `Page<T>`

> `/hexagonal-architecture-skill` — ports are interfaces; no implementations here

---

### 4. Application Services (`call-center-application`)

- [ ] `ProcessAlertService` — implements `ProcessAlertUseCase`:
  - [ ] Save to `AlertEventStore`
  - [ ] Handle `RESOLVED` status (resolve incident if open)
  - [ ] `DedupPort` check
  - [ ] `SuppressionCheckService` check
  - [ ] `RateLimitPort` team + global check
  - [ ] Resolve on-call via `TeamStore` + `Team.currentOnCall()`
  - [ ] Create `Incident` and save via `IncidentStore`
  - [ ] Mark dedup active
  - [ ] Increment rate-limit counters
  - [ ] Delegate to `CallOrchestrationService.initiateCall()`

- [ ] `SuppressionCheckService` — pure function, no I/O:
  - [ ] `isSuppressed(Alert, Instant, List<SuppressionRule>): boolean`

- [ ] `OnCallResolverService` — resolves fallback chain:
  - [ ] Primary on-call from team
  - [ ] Fallback team (configurable name)
  - [ ] Returns `Optional<OnCallEntry>`

- [ ] `CallOrchestrationService`:
  - [ ] `initiateCall(Incident, OnCallEntry)` — calls `VoiceCallPort`, records `CallAttempt`
  - [ ] `handleOutcome(UUID attemptId, CallOutcome, String dtmf)` — retries or escalates

- [ ] `AcknowledgeIncidentService` — implements `AcknowledgeIncidentUseCase`
- [ ] `EscalateIncidentService` — implements `EscalateIncidentUseCase`
- [ ] `TeamManagementService` — implements `ManageTeamUseCase` + `ManageOnCallUseCase`
- [ ] `SuppressionManagementService` — implements `ManageSuppressionUseCase`
- [ ] `IncidentQueryService` — implements `QueryIncidentsQuery`

> `/clean-code` — one responsibility per service; no god classes

---

### 5. In-Memory Adapters (`call-center-adapter`)

Replace all real backends with simple in-memory implementations for v0.1.

- [ ] `out/persistence/inmemory/InMemoryAlertEventStore` — `CopyOnWriteArrayList`
- [ ] `out/persistence/inmemory/InMemoryIncidentStore` — `ConcurrentHashMap<UUID, Incident>`
- [ ] `out/persistence/inmemory/InMemoryTeamStore` — `ConcurrentHashMap<String, Team>`; pre-populated from dev config
- [ ] `out/persistence/inmemory/InMemorySuppressionRuleStore`
- [ ] `out/state/inmemory/InMemoryDedupAdapter` — `ConcurrentHashMap` with manual TTL via `Instant.isAfter()`
- [ ] `out/state/inmemory/InMemoryRateLimitAdapter` — counter map keyed by `team + currentHour`
- [ ] `out/call/mock/MockVoiceCallAdapter` — logs the call, returns `CallInitResult("MOCK-CALLSID-" + UUID)`
- [ ] `out/scheduling/inmemory/InMemoryRetrySchedulerAdapter` — uses `ScheduledExecutorService` for delayed retries

> In-memory implementations are production-quality code — tests depend on them

---

### 6. REST Adapters — Webhook (`call-center-adapter`)

- [ ] `in/rest/webhook/GrafanaWebhookResource`:
  - [ ] `POST /webhook/grafana` — authenticated, processes all alerts in payload
  - [ ] Always returns `200 OK` for authenticated requests
  - [ ] `@RunOnVirtualThread`

- [ ] `in/rest/webhook/GrafanaWebhookAuthFilter` — validates `X-Grafana-Webhook-Secret` via `@ServerRequestFilter`
- [ ] `in/rest/webhook/GrafanaPayload` — request DTO matching Grafana Alertmanager format
- [ ] `in/rest/webhook/GrafanaAlertMapper` — maps `GrafanaPayload` → `Alert` domain object

> `/quarkus` for `@ServerRequestFilter` and RESTEasy Reactive patterns

---

### 7. REST Adapters — Twilio Callback (`call-center-adapter`)

- [ ] `in/rest/callback/TwilioCallbackResource`:
  - [ ] `POST /callback/twilio?incident={id}&attempt={id}`
  - [ ] Parses form-encoded Twilio body
  - [ ] Routes `Digits=1` → `AcknowledgeIncidentUseCase`
  - [ ] Routes `Digits=9` → `EscalateIncidentUseCase`
  - [ ] Routes no-answer/failed → `CallOrchestrationService.handleOutcome()`
  - [ ] Returns `200` with `<Response/>`

- [ ] `in/rest/callback/TwilioCallbackValidator` — **v0.1: skip signature validation** (log a warning); full validation added in v0.3

---

### 8. REST Adapters — Admin API (`call-center-adapter`)

One thin resource class per domain area. Each maps DTO → command → use case → response DTO.

- [ ] `in/rest/admin/TeamAdminResource` — `GET/POST /admin/teams`, `GET/PUT/DELETE /admin/teams/{id}`
- [ ] `in/rest/admin/OnCallAdminResource` — `GET/PUT /admin/teams/{id}/oncall`, `GET/POST/DELETE /admin/teams/{id}/schedule/{eid}`
- [ ] `in/rest/admin/IncidentAdminResource` — `GET /admin/incidents`, `GET /admin/incidents/{id}`, `POST /admin/incidents/{id}/acknowledge`
- [ ] `in/rest/admin/SuppressionAdminResource` — `GET/POST /admin/suppressions`, `DELETE /admin/suppressions/{id}`
- [ ] `in/rest/admin/dto/` — request/response DTOs + mappers for all admin resources
- [ ] `in/rest/admin/AdminAuthFilter` — validates `Authorization: Bearer` token via `@ServerRequestFilter`

---

### 9. Error Handling & Common (`call-center-adapter`)

- [ ] `common/ErrorResponse.java` — standard error DTO: `code`, `message`, optional `incidentId`
- [ ] `common/GlobalExceptionMapper` — `@Provider` mapping known exceptions to `ErrorResponse`:
  - [ ] `TeamNotFoundException` → 404
  - [ ] `IncidentNotFoundException` → 404
  - [ ] `AlreadyAcknowledgedException` → 409
  - [ ] `ValidationException` → 400
  - [ ] Catch-all → 500

---

### 10. Bootstrap & Configuration (`call-center-bootstrap`)

- [ ] `CallCenterApplication.java` — Quarkus entry point (can be empty, just the module anchor)
- [ ] `InMemoryAdapterConfig.java` — CDI `@ApplicationScoped` producers wiring in-memory adapters to ports:
  ```java
  @Produces @ApplicationScoped
  IncidentStore incidentStore() { return new InMemoryIncidentStore(); }
  ```
- [ ] `application.properties` with all `callcenter.*` keys (see design.md §8)
- [ ] Dev profile config in `application.properties` using `%dev.` prefix — pre-seed a test team "payments" and a dummy webhook secret
- [ ] Quarkus extensions to add:
  - [ ] `quarkus-resteasy-reactive-jackson`
  - [ ] `quarkus-smallrye-openapi` (Swagger UI)
  - [ ] `quarkus-smallrye-health`
  - [ ] `quarkus-arc`
- [ ] Health check: `CallCenterHealthCheck` — liveness always UP; readiness checks in-memory store is initialized

> `/quarkus` for CDI producer patterns and extension setup

---

### 11. OpenAPI / Swagger

- [ ] Annotate all REST resources with `@Operation`, `@APIResponse`, `@Tag`
- [ ] Annotate all DTOs with `@Schema`
- [ ] Verify live spec at `/q/openapi` matches `doc/openapi.yaml`
- [ ] Enable Swagger UI in dev profile: `quarkus.swagger-ui.always-include=true`

> `/framework-docs-researcher` for SmallRye OpenAPI annotation reference if needed

---

### 12. v0.1 Tests

- [ ] **Domain unit tests** (no Quarkus, no mocks needed):
  - [ ] `AlertFingerprintTest` — verify SHA-256 stability
  - [ ] `IncidentTest` — `acknowledge()` state transitions, double-ack throws
  - [ ] `SuppressionRuleTest` — `matches()` with regex patterns and time bounds
  - [ ] `TeamTest` — `currentOnCall()` with overlapping and expired entries

- [ ] **Application service unit tests** (Mockito, no Quarkus):
  - [ ] `ProcessAlertServiceTest` — dedup hit, suppressed, rate-limited, happy path
  - [ ] `CallOrchestrationServiceTest` — retry scheduling, max retries → escalate

- [ ] **REST integration tests** (`@QuarkusTest` + RestAssured):
  - [ ] `GrafanaWebhookResourceTest` — valid payload, missing secret (401), malformed (400)
  - [ ] `TeamAdminResourceTest` — CRUD happy path
  - [ ] `IncidentAdminResourceTest` — list, get, manual acknowledge
  - [ ] `SuppressionAdminResourceTest` — create, list, delete

> `/quarkus` for `@QuarkusTest` setup and RestAssured patterns
> `/clean-code` chapters/tests.md for test structure guidance

---

### v0.1 Done When

- [ ] `./gradlew quarkusDev` starts without errors
- [ ] Swagger UI loads at `http://localhost:8080/q/swagger-ui`
- [ ] `POST /webhook/grafana` with a valid payload logs a mock call and creates an incident
- [ ] `GET /admin/incidents` returns the incident
- [ ] `POST /admin/incidents/{id}/acknowledge` transitions it to ACKNOWLEDGED
- [ ] All unit and integration tests pass: `./gradlew test`

---
---

## v0.2 — Real Persistence: PostgreSQL + Redis

**Goal:** Replace the in-memory adapters with a real PostgreSQL database (via Hibernate ORM + Panache) and real Redis (for dedup and rate limiting). All business logic remains unchanged — only adapters are swapped.

Quarkus Dev Services automatically starts PostgreSQL and Redis containers in dev and test mode — no manual Docker setup needed for developers.

---

### 1. Dependencies

- [ ] Add to `call-center-adapter/build.gradle` dependencies:
  - [ ] `quarkus-hibernate-orm-panache`
  - [ ] `quarkus-jdbc-postgresql`
  - [ ] `quarkus-flyway`
  - [ ] `quarkus-redis-client`
- [ ] Add to `call-center-bootstrap/build.gradle` test dependencies:
  - [ ] `quarkus-test-containers` (Testcontainers, for integration tests in CI where Dev Services are unavailable)

> `/quarkus` for Panache repository vs active record pattern decision
> `/framework-docs-researcher` for Quarkus Redis client API

---

### 2. Database Schema (Flyway)

- [ ] Create `src/main/resources/db/migration/V1__initial_schema.sql` in `adapter` module (full schema from design.md §7)
- [ ] Verify Flyway runs on startup: `quarkus.flyway.migrate-at-start=true`
- [ ] Add `%dev.quarkus.datasource.devservices.enabled=true` (Quarkus Dev Services auto-starts Postgres)
- [ ] Add `%test.quarkus.datasource.devservices.enabled=true`

---

### 3. JPA Entities (`call-center-adapter`)

All in `out/persistence/jpa/entity/` — these never leave the adapter.

- [ ] `AlertEventEntity` — maps `alert_event` table
- [ ] `IncidentEntity` — maps `incident` table; `@OneToMany` to `CallAttemptEntity`
- [ ] `CallAttemptEntity` — maps `call_attempt` table
- [ ] `TeamEntity` — maps `team` table; `@OneToMany` to `OnCallEntryEntity`
- [ ] `OnCallEntryEntity` — maps `on_call_entry` table
- [ ] `SuppressionRuleEntity` — maps `suppression_rule` table

> `/quarkus` for Panache entity annotations and `@MappedSuperclass` patterns

---

### 4. Mappers (`call-center-adapter`)

Convert between JPA entities and domain objects. No business logic in mappers.

- [ ] `out/persistence/jpa/mapper/IncidentMapper` — `toDomain(IncidentEntity)`, `toEntity(Incident)`; also maps nested `CallAttemptEntity` ↔ `CallAttempt`
- [ ] `out/persistence/jpa/mapper/TeamMapper` — also maps nested `OnCallEntryEntity` ↔ `OnCallEntry`
- [ ] `out/persistence/jpa/mapper/AlertEventMapper`
- [ ] `out/persistence/jpa/mapper/SuppressionRuleMapper`

---

### 5. JPA Adapters (`call-center-adapter`)

Replace in-memory adapters. Implement the same output port interfaces.

- [ ] `out/persistence/jpa/AlertEventJpaAdapter` — implements `AlertEventStore`; plain `persist()`
- [ ] `out/persistence/jpa/IncidentJpaAdapter` — implements `IncidentStore`:
  - [ ] `findActiveByFingerprint` — JPQL: `status != 'RESOLVED'`
  - [ ] `save()`, `update()`, `findById()`, `findAll()` with filter + pagination
- [ ] `out/persistence/jpa/TeamJpaAdapter` — implements `TeamStore`
- [ ] `out/persistence/jpa/SuppressionRuleJpaAdapter` — implements `SuppressionRuleStore`:
  - [ ] `findActiveAt(Instant)` — `valid_from <= :now AND (valid_until IS NULL OR valid_until > :now)`

> `/quarkus` for Panache `PanacheRepository` usage and named query patterns

---

### 6. Redis Adapters (`call-center-adapter`)

- [ ] `out/state/redis/RedisDedupAdapter` — implements `DedupPort`:
  - [ ] `isActive(fp)` → `GET dedup:{fp.value}`
  - [ ] `markActive(fp, id, ttl)` → `SET dedup:{fp.value} {id} EX {ttl.seconds}`
  - [ ] `clear(fp)` → `DEL dedup:{fp.value}`

- [ ] `out/state/redis/RedisRateLimitAdapter` — implements `RateLimitPort`:
  - [ ] `increment(team)` → `INCR ratelimit:team:{team}:{hour}`; `EXPIRE` if count == 1
  - [ ] `isWithinLimit(team, cap)` → compare counter to cap
  - [ ] Same pattern for global counter

- [ ] Add `%dev.quarkus.redis.devservices.enabled=true`

> `/quarkus` for Quarkus Redis client (`RedisClient` vs `ReactiveRedisClient`) — prefer sync client with virtual threads

---

### 7. Bootstrap Wiring Update (`call-center-bootstrap`)

- [ ] Update `InMemoryAdapterConfig` → rename to `PersistenceAdapterConfig`; wire JPA + Redis adapters
- [ ] Keep `InMemory*` adapters available under `%test` profile via `@IfBuildProfile("test")` or Quarkus test profiles
- [ ] Update `application.properties` with datasource and Redis config (see design.md §8)

---

### 8. v0.2 Tests

- [ ] **JPA adapter integration tests** (`@QuarkusTest`, Dev Services):
  - [ ] `IncidentJpaAdapterTest` — save, find by fingerprint, update status, paginated list
  - [ ] `TeamJpaAdapterTest` — CRUD, `findByName`
  - [ ] `SuppressionRuleJpaAdapterTest` — `findActiveAt()` with time-bounded rules

- [ ] **Redis adapter integration tests** (`@QuarkusTest`, Dev Services):
  - [ ] `RedisDedupAdapterTest` — set, check hit, check miss after TTL
  - [ ] `RedisRateLimitAdapterTest` — increment, within-limit, over-limit

- [ ] **Full flow integration test** (data survives restart):
  - [ ] Fire webhook → verify incident persisted in DB
  - [ ] Acknowledge → verify status updated in DB
  - [ ] Fire same alert again within dedup window → verify not duplicated

> `/quarkus` for Dev Services configuration and `@QuarkusTestResource` patterns

---

### v0.2 Done When

- [ ] `./gradlew quarkusDev` starts with Postgres and Redis auto-provisioned via Dev Services
- [ ] Incidents persist across application restarts
- [ ] Dedup and rate limiting use Redis TTL (verifiable by inspecting Redis with `redis-cli`)
- [ ] All v0.1 tests still pass: `./gradlew test`
- [ ] All new v0.2 integration tests pass

---
---

## v0.3 — Real Twilio + Persistent Scheduling

**Goal:** Replace the mock voice adapter with the real Twilio SDK. Add Twilio callback signature validation. Replace the in-memory retry scheduler with Quartz (persistent, survives restarts).

---

### 1. Dependencies

- [ ] Add to `call-center-adapter/build.gradle` dependencies:
  - [ ] `com.twilio.sdk:twilio` (Twilio Java SDK)
  - [ ] `quarkus-quartz`
- [ ] Add to test dependencies:
  - [ ] `io.quarkiverse.wiremock:quarkus-wiremock` or `com.github.tomakehurst:wiremock-jre8`

> `/framework-docs-researcher` for current Twilio SDK Gradle coordinates and Quarkus Quartz setup

---

### 2. Twilio Voice Adapter (`call-center-adapter`)

- [ ] `out/call/twilio/TwilioVoiceAdapter` — implements `VoiceCallPort`:
  - [ ] Initialize `TwilioRestClient` with `accountSid` + `authToken` from `AppConfig`
  - [ ] Build `Call` via `Call.creator(to, from, twiml)`
  - [ ] Set `.setTimeout()`, `.setStatusCallback()`, `.setStatusCallbackMethod(POST)`
  - [ ] Return `CallInitResult(call.getSid())` on success
  - [ ] Catch `ApiException` → return `CallInitResult.failure(message)`

- [ ] `out/call/twilio/TwimlBuilder`:
  - [ ] `build(messageText, callbackUrl, incidentId, attemptId): String`
  - [ ] Produces TwiML with `<Say>`, `<Gather numDigits="1">`, fallback `<Say>`
  - [ ] Message template: team, alertName, stf, description, retry interval (see architecture.md §7)

> `/quarkus` for `@ApplicationScoped` Twilio client initialisation with `@Observes StartupEvent`

---

### 3. Twilio Callback Signature Validation

- [ ] `in/rest/callback/TwilioCallbackValidator` — full implementation:
  - [ ] Use Twilio SDK `RequestValidator.validate(url, params, signature)`
  - [ ] Inject `authToken` from `AppConfig`
  - [ ] Return `403` on invalid signature
  - [ ] Log warning (not error) on validation failure — could be misconfigured URL

---

### 4. Quartz Retry Scheduler (`call-center-adapter`)

Replace `InMemoryRetrySchedulerAdapter` with persistent Quartz-backed implementation.

- [ ] `out/scheduling/quartz/QuartzRetryAdapter` — implements `RetrySchedulerPort`:
  - [ ] `scheduleRetry(incidentId, attemptId, delay)`:
    - Build `JobDetail` for `RetryCallJob` with `JobDataMap { incidentId, attemptId }`
    - Build `SimpleTrigger` with `startAt(now + delay)`
    - `scheduler.scheduleJob(jobDetail, trigger)`
  - [ ] `cancelRetry(incidentId)`:
    - `scheduler.deleteJob(JobKey.jobKey("retry-" + incidentId, "retries"))`

- [ ] `out/scheduling/quartz/RetryCallJob` — `implements Job`:
  - [ ] Extract `incidentId` and `attemptId` from `JobDataMap`
  - [ ] Inject `CallOrchestrationService` and call `initiateCall()` for retry
  - [ ] Note: Quartz jobs require CDI-aware `JobFactory` in Quarkus — use `@ApplicationScoped` with Quarkus Quartz CDI support

- [ ] Configure Quartz to use the existing PostgreSQL datasource:
  ```properties
  quarkus.quartz.store-type=jdbc-cmt
  quarkus.quartz.clustered=false
  ```
- [ ] Add Flyway migration `V2__quartz_schema.sql` — Quartz JDBC tables (standard Quartz DDL for PostgreSQL)

> `/quarkus` for Quarkus Quartz CDI job injection pattern
> `/framework-docs-researcher` for Quartz JDBC schema DDL for PostgreSQL

---

### 5. Bootstrap Wiring Update (`call-center-bootstrap`)

- [ ] Update adapter config to wire `TwilioVoiceAdapter` and `QuartzRetryAdapter`
- [ ] Add `%dev` and `%test` profile overrides to keep `MockVoiceCallAdapter` active in dev/test:
  ```properties
  %dev.callcenter.twilio.mock=true
  %test.callcenter.twilio.mock=true
  ```
- [ ] CDI `@IfBuildProfile` or `@LookupIfProperty` to select mock vs real adapter by profile

> `/quarkus` for `@LookupIfProperty` conditional bean selection

---

### 6. v0.3 Tests

- [ ] **TwilioVoiceAdapter test** (WireMock):
  - [ ] `TwilioVoiceAdapterTest` — stub Twilio API, verify `Call.creator()` payload
  - [ ] Test failure path: Twilio returns 500 → `CallInitResult.failure()`

- [ ] **TwimlBuilderTest** — unit test, no Quarkus:
  - [ ] Verify TwiML contains correct team name, alertName, Gather action URL
  - [ ] Verify fallback `<Say>` is present

- [ ] **TwilioCallbackValidatorTest**:
  - [ ] Valid signature → proceeds
  - [ ] Invalid signature → 403

- [ ] **QuartzRetryAdapterTest** (`@QuarkusTest`):
  - [ ] Schedule a retry, verify it fires after delay
  - [ ] Cancel a retry, verify it does not fire

- [ ] **End-to-end smoke test** (`@QuarkusTest` + WireMock Twilio):
  - [ ] Fire webhook → verify Twilio WireMock received a call initiation request
  - [ ] Simulate DTMF callback → verify incident transitions to ACKNOWLEDGED
  - [ ] Fire same alert again within dedup window → verify Twilio was NOT called a second time

---

### v0.3 Done When

- [ ] `POST /webhook/grafana` with a valid critical alert triggers a real Twilio call (or WireMock equivalent in test)
- [ ] Pressing 1 on the call acknowledges the incident in the database
- [ ] No-answer triggers a retry after the configured interval via Quartz
- [ ] After `max-retries`, the incident is escalated (next on-call or fallback channel)
- [ ] All v0.1 and v0.2 tests still pass
- [ ] All v0.3 tests pass: `./gradlew test`

---
---

## Cross-Cutting — Apply to All Versions

These tasks apply throughout, not tied to a specific delivery.

- [ ] **Logging** — use `org.jboss.logging.Logger` (Quarkus native); structured log fields for `incidentId`, `team`, `fingerprint`; mask phone numbers in all log output (`+45XXXX{last4}`)
- [ ] **Health checks** — liveness always UP; readiness checks DB connectivity (v0.2+) and Redis (v0.2+)
- [ ] **Metrics** — expose via `/q/metrics`; key counters: `callcenter.alerts.received`, `callcenter.alerts.suppressed`, `callcenter.calls.initiated`, `callcenter.calls.acknowledged`, `callcenter.incidents.open`
- [ ] **ArchUnit tests** — add to a dedicated `architecture-test` Gradle sub-project; enforce inward dependency rules (see design.md §12)
- [ ] **`/code-simplicity-reviewer`** — run after completing each feature block before moving to the next version

---

## Skill Quick Reference

| Task type | Skill to invoke |
|---|---|
| Setting up Quarkus extensions, CDI, config | `/quarkus` |
| Checking layer boundaries, port placement | `/hexagonal-architecture-skill` |
| Naming, function size, error handling review | `/clean-code` |
| Reviewing completed feature for over-engineering | `/code-simplicity-reviewer` |
| Looking up extension docs (Quartz, Redis, OpenAPI) | `/framework-docs-researcher` |

---

*Document version: 1.0 — 2026-03-28*
