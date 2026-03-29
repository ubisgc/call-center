---
name: ServerRequestFilter Pattern in this Project
description: How @ServerRequestFilter classes are wired and the correct return type to use
type: project
---

Filter classes (AdminAuthFilter, GrafanaWebhookAuthFilter, TwilioCallbackValidator) are annotated `@Vetoed` to prevent CDI auto-discovery as class beans. They are wired via producer methods in AdapterConfig.

The correct return type for @ServerRequestFilter methods is `Optional<RestResponse<Void>>`, NOT `void` with `context.abortWith()`. Using `void` + `abortWith` on a @RunOnVirtualThread resource returns 400 instead of the intended status code.

**Why:** Quarkus 3.9.5 with @RunOnVirtualThread resources — `context.abortWith(Response.status(UNAUTHORIZED).build())` in a void filter method returns 400 to the client instead of 401. Using `Optional<RestResponse<Void>>` works correctly.

**How to apply:** Always write filters as:
```java
@ServerRequestFilter
public Optional<RestResponse<Void>> filterX(ContainerRequestContext ctx) {
    if (shouldReject) return Optional.of(RestResponse.status(Status.UNAUTHORIZED));
    return Optional.empty();
}
```
