---
name: CDI Producer Ambiguity Pattern
description: How to avoid CDI ambiguous dependency errors when using producer methods for classes that implement multiple interfaces
type: project
---

When a service class (e.g., TeamManagementService) implements multiple interfaces (ManageTeamUseCase, ManageOnCallUseCase), produce it once under the CONCRETE type. CDI automatically exposes all implemented interfaces as bean types — do NOT add separate delegating producers for each interface. Doing so creates two beans satisfying the same interface and causes DeploymentException.

**Why:** The call-center codebase had ServiceConfig with both `teamManagementService()` returning `TeamManagementService` AND separate `manageTeamUseCase()` and `manageOnCallUseCase()` producers — this caused CDI ambiguity for all downstream injection points.

**How to apply:** In ServiceConfig (or any @Produces config class), only produce the concrete type once. CDI resolves interface injection points via the bean's type set automatically.

Affected services fixed:
- TeamManagementService (ManageTeamUseCase + ManageOnCallUseCase)
- AcknowledgeIncidentService (AcknowledgeIncidentUseCase)
- CallOrchestrationService (HandleCallOutcomeUseCase)
- EscalateIncidentService (EscalateIncidentUseCase)
