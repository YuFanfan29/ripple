# Common development tasks. Run `make` or `make help` to list them.

GO ?= go
MVNW := cd services/content && ./mvnw -B -ntp -q
# Run Compose from the repository root, so it reads .env from there.
COMPOSE := docker compose --project-directory . -f deploy/compose.yaml
# Development keys for access tokens (ADR 0005). .data/ is not committed.
JWT_KEYS := .data/jwt

.DEFAULT_GOAL := help
.PHONY: help keys up down test test-go test-java lint lint-go lint-java fmt fmt-go fmt-java ci

help: ## List available targets
	@grep -hE '^[a-z][a-z-]*:.*## ' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*## "} {printf "  %-10s %s\n", $$1, $$2}'

keys: ## Create a development key pair for access tokens, unless one exists
	@if [ -f $(JWT_KEYS)/private.pem ]; then echo "$(JWT_KEYS)/ already has a key pair."; else \
	  mkdir -p $(JWT_KEYS) && \
	  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out $(JWT_KEYS)/private.pem 2>/dev/null && \
	  openssl pkey -in $(JWT_KEYS)/private.pem -pubout -out $(JWT_KEYS)/public.pem && \
	  chmod 600 $(JWT_KEYS)/private.pem && \
	  echo "Created a development key pair in $(JWT_KEYS)/."; fi

up: keys ## Create development keys if needed, then start the local stack
	$(COMPOSE) up --detach --wait

down: ## Stop the local stack (its data stays in a Docker volume)
	$(COMPOSE) down

test: test-go test-java ## Run all tests

test-go: ## Run Go tests with the race detector
	$(GO) test -race ./...

test-java: ## Run Java tests
	$(MVNW) test

lint: lint-go lint-java ## Check formatting and run static analysis

lint-go: ## Check Go formatting, then run go vet and golangci-lint
	@unformatted="$$(gofmt -l .)"; \
	if [ -n "$$unformatted" ]; then echo "These files need formatting (run make fmt):"; echo "$$unformatted"; exit 1; fi
	$(GO) vet ./...
	@if command -v golangci-lint >/dev/null 2>&1; then golangci-lint run; \
	else echo "golangci-lint is not installed, so it was skipped. CI still runs it."; fi

lint-java: ## Check Java formatting
	$(MVNW) spotless:check

fmt: fmt-go fmt-java ## Format all code

fmt-go: ## Format Go code
	gofmt -w .

fmt-java: ## Format Java code
	$(MVNW) spotless:apply

ci: lint test ## Run the same checks as CI
