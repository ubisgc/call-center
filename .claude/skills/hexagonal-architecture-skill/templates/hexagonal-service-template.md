# Hexagonal Service Template

## Use cases
- [ ] Define primary user/business flows
- [ ] Name each use case in domain language

## Model
- [ ] Entities
- [ ] Value objects
- [ ] Domain invariants
- [ ] Domain behavior

## Application
### Input ports
- [ ] One interface per use case or cohesive use-case group

### Output ports
- [ ] Persistence port(s)
- [ ] External integration port(s)
- [ ] Event/publication port(s) if needed

### Services
- [ ] One implementation per input port or cohesive use-case group
- [ ] Orchestrate model + output ports

## Adapters
### Primary adapters
- [ ] REST / GraphQL / CLI / Messaging entrypoints
- [ ] Request/response DTOs
- [ ] Mappers to input-port commands

### Secondary adapters
- [ ] In-memory adapter for early development/tests
- [ ] Database adapter
- [ ] External API adapter

## Bootstrap
- [ ] Wire adapters to ports
- [ ] Start runtime
- [ ] Keep business logic out

## Tests
- [ ] Model unit tests
- [ ] Application service unit tests
- [ ] Adapter integration tests
- [ ] E2E smoke tests

## Architecture checks
- [ ] ArchUnit rules
- [ ] Maven/module dependency alignment
