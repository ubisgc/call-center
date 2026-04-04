.DEFAULT_GOAL := help
CLUSTER_NAME  := call-center
NAMESPACE     := call-center
IMAGE         := call-center:latest
DOCKERFILE    := call-center-bootstrap/src/main/docker/Dockerfile.jvm

.PHONY: help dev dev-db kind-dev ui kind-up kind-down kind-deploy build-image db-connect db-logs

help: ## Show available targets
	@grep -E '^[a-zA-Z_-]+:.*##' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*##"}; {printf "  \033[36m%-15s\033[0m %s\n", $$1, $$2}'

# ── Local development ──────────────────────────────────────────────────────────
dev: ## Start Quarkus with in-memory backend (no Docker required)
	./gradlew quarkusDev

kind-dev: ## Start Quarkus connected to Kind PostgreSQL
	QUARKUS_PROFILE=kind ./gradlew quarkusDev

ui: ## Start Angular UI dev server (connects to local Quarkus on :8090)
	cd call-center-ui && npm start

# ── Kind cluster ───────────────────────────────────────────────────────────────
kind-up: ## Create Kind cluster and deploy PostgreSQL
	kind create cluster --config k8s/kind-config.yaml
	kubectl apply -f k8s/namespace.yaml
	kubectl apply -f k8s/postgres/
	@echo ""
	@echo "Waiting for PostgreSQL to be ready..."
	kubectl wait --namespace=$(NAMESPACE) --for=condition=ready pod -l app=postgres --timeout=120s
	@echo "Kind cluster ready. PostgreSQL accessible at localhost:5432"
	@echo "Run 'make db-connect' to open a psql session."

kind-down: ## Destroy Kind cluster
	kind delete cluster --name $(CLUSTER_NAME)

kind-deploy: ## Build image and deploy call-center app to Kind
	$(MAKE) build-image
	kubectl apply -f k8s/call-center/

# ── Image management ───────────────────────────────────────────────────────────
build-image: ## Build Quarkus JVM Docker image and load into Kind
	./gradlew build -x test -Dquarkus.profile=kind
	docker build -f $(DOCKERFILE) -t $(IMAGE) call-center-bootstrap
	kind load docker-image $(IMAGE) --name $(CLUSTER_NAME)

# ── Database utilities ─────────────────────────────────────────────────────────
db-connect: ## Open a psql session to Kind PostgreSQL (requires psql client)
	psql -h localhost -p 5432 -U callcenter -d callcenter

db-logs: ## Tail PostgreSQL pod logs in Kind
	kubectl logs --namespace=$(NAMESPACE) -l app=postgres -f
