---
name: Angular Call-Center UI — codebase profile
description: Key patterns and conventions in the Angular frontend at /root/call-center-ui/src/app
type: project
---

This is a standalone-component Angular app (no NgModules) using Angular Material and inject()-based DI throughout. All services are thin HTTP wrappers with no local state — they return Observables directly. Components use OnInit + plain class properties rather than signals or RxJS subjects.

**Why:** Small internal admin tool; deliberate choice to keep it simple with direct HTTP calls rather than a state layer.

**How to apply:** Do not recommend NgRx, state management libs, or RxJS complexity beyond what's already present. The "thin service + component state" pattern is intentional.
