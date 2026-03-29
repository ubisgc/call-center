# call-center

A self-hosted phone alerting service for Grafana LGTM. Receives webhook alerts, resolves on-call routing, and places voice calls via Twilio — without per-user pricing.

## Documentation

- [Architecture](doc/architecture.md) — Component design, alert flow, data model, cost control, and trade-offs
- [kind Design](doc/kind-design.md) — Running the full stack on a local kind cluster

## Calling the API

### Authentication at a glance

| Endpoint | Required header | Dev default |
|---|---|---|
| `POST /webhook/grafana` | `X-Grafana-Webhook-Secret: <secret>` | `dev-secret` |
| All `/admin/*` endpoints | `Authorization: Bearer <key>` | `dev-admin-key` |
| `POST /callback/twilio` | _(none in v0.1)_ | — |

The dev defaults are active when running `./gradlew quarkusDev` with no environment overrides.
Override them for any non-dev deployment via the `WEBHOOK_SECRET` and `ADMIN_API_KEY` environment variables.

### curl examples (dev defaults)

**Fire a Grafana firing alert:**

```bash
curl -s -X POST http://localhost:8080/webhook/grafana \
  -H "Content-Type: application/json" \
  -H "X-Grafana-Webhook-Secret: dev-secret" \
  -d '{
    "receiver": "call-center",
    "status": "firing",
    "alerts": [{
      "status": "firing",
      "fingerprint": "abc123def456abc1",
      "labels": { "alertname": "HighCPU", "team": "platform" },
      "annotations": { "summary": "CPU above 90%" },
      "startsAt": "2026-03-28T10:00:00Z"
    }]
  }'
```

**List incidents:**

```bash
curl -s http://localhost:8080/admin/incidents \
  -H "Authorization: Bearer dev-admin-key" | jq .
```

**Acknowledge an incident:**

```bash
curl -s -X POST http://localhost:8080/admin/incidents/{id}/acknowledge \
  -H "Authorization: Bearer dev-admin-key"
```

**List teams:**

```bash
curl -s http://localhost:8080/admin/teams \
  -H "Authorization: Bearer dev-admin-key" | jq .
```

**Create a suppression rule:**

```bash
curl -s -X POST http://localhost:8080/admin/suppressions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer dev-admin-key" \
  -d '{
    "alertName": "HighCPU",
    "teamName": "platform",
    "startsAt": "2026-03-28T22:00:00Z",
    "endsAt":   "2026-03-29T06:00:00Z",
    "reason":   "Planned maintenance window"
  }'
```

The full interactive API is available at `http://localhost:8080/q/swagger-ui` when running in dev mode.
