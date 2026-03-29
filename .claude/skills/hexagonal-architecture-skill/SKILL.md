---
name: hexagonal-architect
description: Design or refactor Java applications using hexagonal architecture with strict ports-and-adapters boundaries, Maven module separation, and test-first guidance.
---

# Hexagonal Architect

Use this skill when you are asked to:
- design a new Java service or application,
- refactor an existing codebase toward ports and adapters,
- review architecture for clean boundaries,
- propose package/module structures,
- create scaffolding for a Java backend,
- explain where a class belongs in a hexagonal architecture.

## Goal

Produce solutions that follow a strict hexagonal architecture style inspired by the HappyCoders Java tutorial:
- keep business logic in the application core,
- isolate technical details behind ports,
- let dependencies point inward,
- postpone framework and infrastructure decisions where practical,
- make the architecture testable and enforceable.

## Core principles

1. **Business logic is the center**
   - The domain model and use cases are the heart of the system.
   - Frameworks, HTTP, persistence, messaging, and other infrastructure are details.
   - Do not let REST controllers, repositories, ORMs, or framework annotations leak into the core unless there is a strong unavoidable reason.

2. **Depend on ports, not implementations**
   - Incoming use is represented by **primary/input ports**.
   - Outgoing dependencies are represented by **secondary/output ports**.
   - Adapters implement or call these ports.

3. **Dependency rule**
   - Source-code dependencies point from the outside toward the core.
   - Adapters may depend on application ports.
   - Application services may depend on model classes and outgoing ports.
   - Model classes must not depend on ports, adapters, frameworks, or infrastructure concerns.

4. **Frameworks are details**
   - Do not build the architecture around Spring, Quarkus, JPA, or REST.
   - Treat those as replaceable adapters or bootstrap concerns.

5. **Use cases over generic service blobs**
   - Organize application services around business use cases.
   - Prefer small, explicit use-case classes or cohesive service classes over broad “god services”.

## Default Maven module layout

When designing a project from scratch, prefer this module layout:

```text
project/
├── model
├── application
├── adapter
└── bootstrap
```

### Responsibilities

#### `model`
Contains the domain model only.
- Entities
- Value objects
- Domain invariants
- Domain behavior

Rules:
- No dependency on `application`, `adapter`, or `bootstrap`
- No framework annotations unless explicitly required and justified
- Keep the model expressive and business-focused

#### `application`
Contains the application core around the model.
- Input ports
- Output ports
- Use-case/domain services
- Application orchestration logic

Rules:
- Depends on `model`
- Must not depend on adapter implementations
- Must not contain transport or persistence implementation details

#### `adapter`
Contains all primary and secondary adapters.
- REST controllers/endpoints
- CLI entry adapters
- Messaging consumers/producers
- Persistence implementations
- External API clients

Rules:
- Depends on `application` and `model` only where needed
- Must interact with the core through ports
- Keep mapping and protocol concerns here

#### `bootstrap`
Contains composition root and startup wiring.
- Instantiate adapters and services
- Configure dependency injection / runtime wiring
- Start servers, schedulers, or runtime containers

Rules:
- No business logic
- Keep it focused on assembly and startup

## Default package layout

When creating package structures, prefer:

```text
eu.example.app.model

eu.example.app.application
├── port
│   ├── in
│   └── out
│       └── persistence
└── service

eu.example.app.adapter
├── in
│   └── rest
└── out
    └── persistence
        ├── inmemory
        └── jpa

eu.example.app.bootstrap
```

Adjust package names to the project namespace, but preserve the separation.

## Class placement rules

Use these rules whenever deciding where code belongs:

### Put code in `model` when it:
- represents a core business concept,
- enforces an invariant,
- encapsulates domain behavior,
- is independent of transport, persistence, or frameworks.

Examples:
- `Product`
- `Cart`
- `Money`
- `Quantity`

### Put code in `application.port.in` when it:
- defines what the system offers to driving actors,
- represents a use-case boundary.

Examples:
- `AddToCartUseCase`
- `GetCartQuery`
- `EmptyCartUseCase`

### Put code in `application.port.out` when it:
- defines what the core needs from external systems.

Examples:
- `LoadCartPort`
- `SaveCartPort`
- `FindProductsPort`
- `PublishDomainEventPort`

### Put code in `application.service` when it:
- implements an input port,
- orchestrates domain objects,
- coordinates calls to output ports,
- enforces application-level workflow.

Examples:
- `AddToCartService`
- `GetCartService`

### Put code in `adapter.in.*` when it:
- receives requests from the outside,
- translates protocols into input-port calls,
- maps HTTP, messaging, or CLI input to use cases.

Examples:
- REST resources/controllers
- request/response DTOs
- CLI command handlers

### Put code in `adapter.out.*` when it:
- implements output ports,
- talks to databases, queues, filesystems, or remote APIs,
- translates external data into domain/application types.

Examples:
- JPA repositories behind port implementations
- SQL adapters
- in-memory repositories
- HTTP clients for external services

### Put code in `bootstrap` when it:
- wires implementations together,
- creates the runtime application,
- configures the server or container.

## Coding instructions

When generating or refactoring code:

1. Start from the use case and domain language.
2. Define the domain model before framework endpoints when feasible.
3. Create input ports before controllers.
4. Create output ports before persistence implementations.
5. Keep DTOs out of the domain model.
6. Prefer explicit mappers at adapter boundaries.
7. Keep adapters thin and application services focused.
8. Avoid anemic domain models when behavior naturally belongs in the domain.
9. Avoid putting business rules in controllers, repositories, entities annotated for ORM, or configuration classes.
10. Avoid leaking `Response`, `EntityManager`, `HttpServletRequest`, framework events, or database records into the core.

## Refactoring workflow

When asked to migrate an existing layered application toward hexagonal architecture, proceed in this order:

1. Identify core business use cases.
2. Extract domain concepts and invariants into `model`.
3. Define input ports for the use cases.
4. Define output ports for persistence/integration needs.
5. Move orchestration into `application.service`.
6. Convert controllers and external integrations into adapters.
7. Create a composition root in `bootstrap`.
8. Add architecture tests to prevent regressions.

## Testing strategy

Follow this testing preference unless the user asks otherwise:
- Unit test each **domain entity/value object**.
- Unit test each **application service/use case**.
- Integration test each **adapter**.
- Add end-to-end tests for the most important user flows.

### Test guidance

- Domain tests should not need frameworks.
- Application-service tests should mock output ports.
- Adapter tests should verify mapping and protocol behavior.
- End-to-end tests should verify the whole path from entry adapter to persistence adapter.

## Architecture enforcement

Whenever architecture compliance matters, recommend or generate **ArchUnit** tests.

Enforce at least these rules:
- `model..` must not depend on `application..`, `adapter..`, or `bootstrap..`
- `application..` must not depend on `adapter..` or `bootstrap..`
- `adapter..` may depend on `application.port..` but should not call internal application services directly unless the design intentionally exposes them
- `bootstrap..` may wire everything but should not contain business rules

If module boundaries exist, also align Maven dependencies so the build reflects the architecture.

## Output expectations

When helping with architecture work, prefer this response structure:

1. **Use cases**
2. **Module structure**
3. **Package structure**
4. **Port definitions**
5. **Adapter responsibilities**
6. **Dependency rules**
7. **Testing plan**
8. **Example scaffolding or code**

When reviewing existing code, explicitly flag:
- business logic in adapters,
- framework leakage into the core,
- missing ports,
- repository interfaces placed in the wrong layer,
- DTO/domain conflation,
- direction-of-dependency violations.

## Decision rules

When there is ambiguity:
- choose clearer boundaries over convenience,
- choose explicit ports over hidden framework coupling,
- choose domain language over technical naming,
- choose simpler module/package structures for small projects,
- but preserve inward dependency flow even in a simplified design.

## Small-project simplification

For very small codebases, you may collapse physical modules while keeping logical package boundaries. If you do this:
- still separate `model`, `application`, `adapter`, and `bootstrap` packages,
- still enforce dependency direction conceptually or with ArchUnit,
- clearly state that the simplification is physical only, not architectural.

## What not to do

Do not:
- put JPA entities at the center of the design,
- expose database schemas as domain models,
- let controllers call repositories directly,
- let adapters bypass ports,
- place business rules in mapper classes,
- make bootstrap/configuration classes part of the business flow,
- tie the core to a specific framework unless the user explicitly requests that tradeoff.

## Reusable template

When asked to scaffold a new service, use the structure from `templates/hexagonal-service-template.md`.
When asked for a review checklist, use `templates/review-checklist.md`.
When the user wants an example target layout, use `examples/project-tree.txt`.
