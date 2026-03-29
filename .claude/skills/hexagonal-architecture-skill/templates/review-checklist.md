# Hexagonal Architecture Review Checklist

## Boundaries
- [ ] Are dependencies pointing inward?
- [ ] Does the model avoid framework and infrastructure dependencies?
- [ ] Does the application layer avoid adapter implementation dependencies?
- [ ] Are adapters using ports rather than bypassing the core?

## Domain design
- [ ] Are core business rules inside the model or application services?
- [ ] Are value objects immutable where appropriate?
- [ ] Are domain names business-oriented rather than technical?

## Ports and adapters
- [ ] Are incoming use cases expressed as input ports?
- [ ] Are external needs expressed as output ports?
- [ ] Are adapters thin and focused on translation?
- [ ] Are DTOs prevented from leaking into the core?

## Testing
- [ ] Are domain objects unit tested without frameworks?
- [ ] Are application services unit tested with mocked output ports?
- [ ] Are adapters covered with integration tests?
- [ ] Are key flows covered by end-to-end tests?

## Enforcement
- [ ] Are ArchUnit rules present?
- [ ] Do Maven modules reflect the architectural boundaries?
- [ ] Is bootstrap limited to wiring and startup?
