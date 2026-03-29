# Call-Center on kind — Local Kubernetes Design

## Quick Start

All operations are available via the root `Makefile`. Run `make help` to list all targets.

| Goal | Command |
|---|---|
| Local dev (H2 embedded, no Docker) | `make dev` |
| Create Kind cluster + PostgreSQL | `make kind-up` |
| Connect Quarkus to Kind PostgreSQL | `make kind-dev` |
| Deploy app to Kind | `make kind-deploy` |
| Open psql session to Kind DB | `make db-connect` |
| Destroy Kind cluster | `make kind-down` |
| Start Angular UI | `make ui` |

### Prerequisites
- Docker 24+
- kind 0.22+ (`brew install kind` / `go install sigs.k8s.io/kind@latest`)
- kubectl 1.29+
- psql client (for `make db-connect`)
- JDK 21
- Node.js 20+

---

> Runs the full call-center stack (app + PostgreSQL + Redis) on a local
> [kind](https://kind.sigs.k8s.io/) cluster. Intended for integration testing,
> demo, and pre-prod validation before deploying to a real cluster.
>
> Complements: [design.md](design.md) · [architecture.md](architecture.md)

---

## Table of Contents

1. [Goals and Scope](#1-goals-and-scope)
2. [Prerequisites](#2-prerequisites)
3. [Cluster Layout](#3-cluster-layout)
4. [Container Image Strategy](#4-container-image-strategy)
5. [Manifest Structure](#5-manifest-structure)
6. [Configuration and Secrets](#6-configuration-and-secrets)
7. [Networking](#7-networking)
8. [Quick-Start Runbook](#8-quick-start-runbook)
9. [Verification Checklist](#9-verification-checklist)
10. [Teardown](#10-teardown)
11. [Troubleshooting](#11-troubleshooting)
12. [CI Integration](#12-ci-integration)

---

## 1. Goals and Scope

| Goal | Detail |
|---|---|
| Local end-to-end stack | App + PostgreSQL in-cluster; dedup/rate-limit in-process — no Redis required |
| Image parity with production | Same JVM image used in kind and on the real cluster |
| One-command setup | `make kind-up` brings the cluster to a running, verified state |
| Secret hygiene | Kubernetes `Secret` objects hold credentials; no plain-text values in tracked YAML |
| Twilio | Still mocked (MockVoiceCallAdapter); full Twilio wires in v0.3 |

**Not in scope for kind:**

- TLS termination (plain HTTP on the kind `extraPortMapping`)
- Persistent volume backup/restore
- Multi-replica, resource-limit tuning

---

## 2. Prerequisites

| Tool | Minimum version | Install |
|---|---|---|
| Docker | 24+ | https://docs.docker.com/get-docker/ |
| kind | 0.22+ | `brew install kind` / [releases](https://github.com/kubernetes-sigs/kind/releases) |
| kubectl | 1.29+ | `brew install kubectl` |
| Java + Gradle | JDK 21 | `sdk install java 21-tem` |
| (optional) make | any | `brew install make` |

Verify:

```bash
docker info
kind version
kubectl version --client
java -version
```

---

## 3. Cluster Layout

### kind cluster configuration

`k8s/kind-cluster.yaml` defines a single-node cluster (control-plane doubles as worker) with two host port mappings:

| Host port | Container port | Purpose |
|---|---|---|
| `8080` | `30080` | call-center app (NodePort) |
| `5050` | `30050` | pgAdmin or psql tunnel (optional) |

Single-node is sufficient for local dev. Add worker nodes to `k8s/kind-cluster.yaml` if you want to test pod scheduling.

### Namespace

All resources live in the `call-center` namespace. No cluster-level resources required beyond the namespace itself.

### Workloads

| Workload | Kind | Replicas | Image |
|---|---|---|---|
| `call-center` | Deployment | 1 | `call-center:latest` (locally built, loaded into kind) |
| `postgres` | StatefulSet | 1 | `postgres:16-alpine` |

PostgreSQL uses a `PersistentVolumeClaim` backed by kind's default `standard` storage class (hostPath). Dedup and rate-limit state is held in-memory inside the app process — no Redis required.

---

## 4. Container Image Strategy

### Building the JVM image

The bootstrap module's `Dockerfile.jvm` produces a layered JVM image. No Quarkus container-image extension is required — the image is built with plain `docker build`.

```
call-center-bootstrap/
└── src/main/docker/
    └── Dockerfile.jvm        # multi-stage: builder + runtime
```

**Build steps:**

```bash
# 1. Compile and package (skip tests for speed)
./gradlew :call-center-bootstrap:quarkusBuild -x test

# 2. Build the Docker image
docker build \
  -t call-center:latest \
  -f call-center-bootstrap/src/main/docker/Dockerfile.jvm \
  call-center-bootstrap/

# 3. Load into kind (bypasses the registry — no push needed)
kind load docker-image call-center:latest --name call-center
```

The `imagePullPolicy: Never` in the Deployment tells the kubelet to use the locally-loaded image and never attempt a registry pull.

### Image tagging

For kind, `call-center:latest` is sufficient. In CI, tag with the git short SHA:

```bash
TAG=$(git rev-parse --short HEAD)
docker build -t call-center:${TAG} ...
kind load docker-image call-center:${TAG} --name call-center
# then patch the Deployment image reference
kubectl set image deployment/call-center call-center=call-center:${TAG} -n call-center
```

---

## 5. Manifest Structure

```
k8s/
├── kind-config.yaml            kind cluster config (not a k8s manifest)
├── namespace.yaml
│
├── postgres/
│   ├── secret.yaml             DB credentials (gitignored; see secret.yaml.example)
│   ├── statefulset.yaml
│   └── service.yaml            ClusterIP + NodePort 30432 for host psql access
│
└── call-center/
    ├── configmap.yaml          non-secret app config
    ├── secret.yaml             credentials (gitignored)
    ├── deployment.yaml
    └── service.yaml            NodePort 30080 → 8080
```

`k8s/postgres/secret.yaml` and `k8s/call-center/secret.yaml` are `.gitignore`d.
Commit only the `.example` counterparts.

---

## 6. Configuration and Secrets

### Non-secret config (ConfigMap)

`call-center/configmap.yaml` carries all `callcenter.*` properties that are safe to commit:

```
QUARKUS_HTTP_PORT=8080
CALLCENTER_CALL_MAX_RETRIES=3
CALLCENTER_CALL_RETRY_INTERVAL_SECONDS=180
CALLCENTER_CALL_TIMEOUT_SECONDS=30
CALLCENTER_DEDUP_WINDOW_MINUTES=30
CALLCENTER_RATELIMIT_GLOBAL_CAP_PER_HOUR=50
CALLCENTER_RATELIMIT_DEFAULT_TEAM_CAP_PER_HOUR=5
CALLCENTER_FALLBACK_TEAM_NAME=none
CALLCENTER_SERVER_BASE_URL=http://localhost:8080
QUARKUS_DATASOURCE_DB_KIND=postgresql
QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://postgres:5432/callcenter
QUARKUS_FLYWAY_MIGRATE_AT_START=true
```

### Secrets

`call-center/secret.yaml` (not committed) holds:

```
CALLCENTER_WEBHOOK_SECRET
CALLCENTER_ADMIN_API_KEY
DB_USER           (also used by the postgres StatefulSet)
DB_PASSWORD
```

`postgres/secret.yaml` holds `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB` — must match the call-center `DB_*` values.

### MicroProfile Config / Quarkus env-var mapping

Quarkus maps environment variables to config keys by converting to uppercase and replacing `.` with `_`. For example:

| `application.properties` key | Environment variable |
|---|---|
| `callcenter.webhook.secret` | `CALLCENTER_WEBHOOK_SECRET` |
| `quarkus.datasource.jdbc.url` | `QUARKUS_DATASOURCE_JDBC_URL` |
| `quarkus.redis.hosts` | `QUARKUS_REDIS_HOSTS` |

---

## 7. Networking

```
┌─────────────────────────────────────────────────────┐
│  kind cluster (single node)                          │
│                                                      │
│  namespace: call-center                              │
│                                                      │
│  ┌──────────────┐   ClusterIP    ┌──────────────┐   │
│  │  call-center │──────────────▶│   postgres   │   │
│  │  :8080       │               │   :5432      │   │
│  └──────┬───────┘               └──────┬───────┘   │
│         │                              │            │
│  NodePort 30080                 NodePort 30432      │
└─────────┼──────────────────────────────┼────────────┘
          │ hostPort 8080                │ hostPort 5432
          ▼                              ▼
    localhost:8080                 localhost:5432
```

- `postgres` Service exposes ClusterIP (for call-center) and NodePort 30432 (for `make db-connect` from host).
- `call-center` Service is `NodePort 30080`, mapped to `localhost:8080`.
- Dedup and rate-limit state lives inside the call-center process — no Redis pod required.

For real Twilio in v0.3, expose the callback URL via ngrok or a public ingress:

```bash
ngrok http 8080
# Set TWILIO_CALLBACK_URL=https://<ngrok-host> in call-center/secret.yaml
```

---

## 8. Quick-Start Runbook

### Step 1 — Create the kind cluster

```bash
kind create cluster --name call-center --config k8s/kind-cluster.yaml
kubectl cluster-info --context kind-call-center
```

### Step 2 — Build and load the image

```bash
./gradlew :call-center-bootstrap:quarkusBuild -x test
docker build -t call-center:latest \
  -f call-center-bootstrap/src/main/docker/Dockerfile.jvm \
  call-center-bootstrap/
kind load docker-image call-center:latest --name call-center
```

### Step 3 — Create secrets

```bash
# Copy templates and fill in values
cp k8s/postgres/secret.yaml.example k8s/postgres/secret.yaml
cp k8s/call-center/secret.yaml.example k8s/call-center/secret.yaml
# Edit the files: replace <CHANGE_ME> placeholders
```

### Step 4 — Deploy

```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/postgres/
# Wait for postgres to be ready before deploying the app (Flyway runs on startup)
kubectl rollout status statefulset/postgres -n call-center --timeout=60s
kubectl apply -f k8s/call-center/configmap.yaml
kubectl apply -f k8s/call-center/secret.yaml
kubectl apply -f k8s/call-center/deployment.yaml
kubectl apply -f k8s/call-center/service.yaml
kubectl rollout status deployment/call-center -n call-center --timeout=90s
```

Or with kustomize:

```bash
kubectl apply -k k8s/
```

### Step 5 — Verify

```bash
# Health
curl http://localhost:8080/q/health

# Swagger UI
open http://localhost:8080/q/swagger-ui

# Fire a test webhook
curl -s -X POST http://localhost:8080/webhook/grafana \
  -H "Content-Type: application/json" \
  -H "X-Grafana-Webhook-Secret: <your-secret>" \
  -d @doc/example-payload.json

# List incidents
curl -s http://localhost:8080/admin/incidents \
  -H "Authorization: Bearer <your-admin-key>" | jq .
```

---

## 9. Verification Checklist

- [ ] `kubectl get pods -n call-center` — all 2 pods `Running`
- [ ] `curl http://localhost:8080/q/health/live` returns `{"status":"UP"}`
- [ ] `curl http://localhost:8080/q/health/ready` returns `{"status":"UP"}`
- [ ] Swagger UI loads at `http://localhost:8080/q/swagger-ui`
- [ ] `POST /webhook/grafana` with valid secret returns `200`
- [ ] `GET /admin/incidents` returns the incident just created
- [ ] `POST /admin/incidents/{id}/acknowledge` transitions status to `ACKNOWLEDGED`
- [ ] App logs show `MockVoiceCallAdapter` firing (not a real Twilio call)
- [ ] `kubectl logs -n call-center deployment/call-center` — no ERROR lines at startup

---

## 10. Teardown

```bash
# Delete just the app (keep the cluster)
kubectl delete -f k8s/call-center/
kubectl delete -f k8s/postgres/

# Delete the whole cluster
kind delete cluster --name call-center
```

---

## 11. Troubleshooting

### Pod stuck in `ImagePullBackOff`

The image was not loaded into kind. Re-run:

```bash
kind load docker-image call-center:latest --name call-center
kubectl rollout restart deployment/call-center -n call-center
```

### Flyway fails on startup (`relation "flyway_schema_history" does not exist`)

PostgreSQL is not yet ready. Check:

```bash
kubectl logs statefulset/postgres -n call-center
kubectl rollout status statefulset/postgres -n call-center
```

Then restart the app:

```bash
kubectl rollout restart deployment/call-center -n call-center
```

### `401 Unauthorized` on webhook

The `CALLCENTER_WEBHOOK_SECRET` in `call-center/secret.yaml` doesn't match the header value. Check:

```bash
kubectl get secret call-center-secret -n call-center -o jsonpath='{.data.CALLCENTER_WEBHOOK_SECRET}' | base64 -d
```

### Port 8080 already in use on host

Another process is using host port 8080. Either stop it, or edit `kind-cluster.yaml` to map to a different host port (e.g. `hostPort: 18080`) and update your curl commands.

---

## 12. CI Integration

In CI (GitHub Actions / GitLab CI), the typical flow is:

```yaml
# .github/workflows/kind-smoke.yml (example)
steps:
  - uses: helm/kind-action@v1
    with:
      cluster_name: call-center
      config: k8s/kind-cluster.yaml

  - name: Build image
    run: |
      ./gradlew :call-center-bootstrap:quarkusBuild -x test
      docker build -t call-center:ci \
        -f call-center-bootstrap/src/main/docker/Dockerfile.jvm \
        call-center-bootstrap/
      kind load docker-image call-center:ci --name call-center

  - name: Deploy
    run: |
      kubectl apply -f k8s/namespace.yaml
      kubectl apply -f k8s/postgres/
      kubectl rollout status statefulset/postgres -n call-center --timeout=60s
      kubectl apply -f k8s/call-center/

  - name: Smoke test
    run: |
      kubectl rollout status deployment/call-center -n call-center --timeout=90s
      curl -f http://localhost:8080/q/health/ready
```

CI uses pre-created `Secret` YAML generated from CI secrets manager (not committed). `secret.yaml.example` documents the required keys.

---

*Document version: 1.0 — 2026-03-28*
