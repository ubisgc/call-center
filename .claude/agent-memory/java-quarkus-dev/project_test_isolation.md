---
name: Test Isolation via InMemoryStoreResetCallback
description: How test state isolation is achieved for @QuarkusTest tests sharing the same application context
type: project
---

All @QuarkusTest tests share one Quarkus application context. In-memory stores accumulate state across test methods, causing ordering-sensitive failures.

Solution: `InMemoryStoreResetCallback` implements `QuarkusTestBeforeEachCallback` and is registered via META-INF/services. It clears TeamStore and SuppressionRuleStore before each test, then re-seeds the `payments` team (required by seeded-data-dependent tests).

**Why:** TeamAdminResourceTest.listTeamsReturns200WithSeededTeam() expects exactly 1 team (the seeded payments team) but fails when createTeamReturns201() runs first. SuppressionAdminResourceTest also benefits from clean state.

**How to apply:** When adding new in-memory stores that are cleared between tests, add a clear step to InMemoryStoreResetCallback. IncidentStore is intentionally NOT cleared because IncidentAdminResourceTest.firingWebhookCreatesIncident uses greaterThanOrEqualTo(1).

Location: call-center-bootstrap/src/test/java/dk/sgc/callcenter/bootstrap/InMemoryStoreResetCallback.java
Service file: call-center-bootstrap/src/test/resources/META-INF/services/io.quarkus.test.junit.callback.QuarkusTestBeforeEachCallback
