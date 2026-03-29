---
name: Call-center Kubernetes infrastructure
description: Kind-based local k8s setup — cluster config, manifest layout, Makefile targets, and key design decisions
type: project
---

All Kubernetes manifests live under `k8s/` in the repo root.

**Why:** Local kind cluster for integration testing, demo, and pre-prod validation. Production cluster deployment is out of scope for now.

**How to apply:** When suggesting infra changes, work within this manifest structure. Do not introduce Helm or kustomize unless the user asks.

### Manifest layout

```
k8s/
├── kind-config.yaml          kind cluster config (single control-plane node)
├── namespace.yaml            namespace: call-center
├── postgres/
│   ├── secret.yaml           POSTGRES_DB/USER/PASSWORD — all "callcenter" for local
│   ├── statefulset.yaml      postgres:16, 1Gi PVC, readinessProbe pg_isready
│   └── service.yaml          ClusterIP "postgres" + NodePort "postgres-external" (30432)
└── call-center/
    ├── configmap.yaml        non-secret app config (QUARKUS_PROFILE=kind, datasource, business props)
    ├── secret.yaml           CALLCENTER_WEBHOOK_SECRET, CALLCENTER_ADMIN_API_KEY, QUARKUS_DATASOURCE_PASSWORD
    ├── deployment.yaml       imagePullPolicy: Never (kind-loaded image), health probes on /q/health/*
    └── service.yaml          NodePort 30080 → host:8080
```

### Port mappings (kind extraPortMappings)

| Host port | NodePort | Purpose |
|---|---|---|
| 8080 | 30080 | call-center app |
| 5432 | 30432 | PostgreSQL direct access |

### Makefile targets

- `make kind-up` — create cluster + deploy postgres, wait for readiness
- `make kind-deploy` — build image, load into kind, apply call-center manifests
- `make kind-down` — delete cluster
- `make build-image` — `./gradlew build -x test` + `docker build` + `kind load`
- `make dev` / `make dev-db` / `make kind-dev` — local Quarkus dev modes
- `make db-connect` — psql to localhost:5432
- `make ui` — Angular dev server

### Credential convention (kind/local only)

All credentials are the literal string "callcenter" for local kind. Secrets use `stringData` so values are not base64-encoded in the YAML. The call-center secret uses `QUARKUS_DATASOURCE_PASSWORD` directly (not DB_PASSWORD) so `envFrom: secretRef` is sufficient with no extra `env:` entries.

### Image strategy

Dockerfile: `call-center-bootstrap/src/main/docker/Dockerfile.jvm`
Image name: `call-center:latest` (for kind); in CI tag with git short SHA.
`imagePullPolicy: Never` — kubelet must never attempt registry pull.
