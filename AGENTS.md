# LocalAdvisor Engineering Guide

> Load `devops-engineer` for Docker, CI/CD, and deployment.
> Load `vue-patterns` for Vue component and state design.
> Load `java-springboot` for Spring Boot conventions.
> Load `typescript` for type system decisions.

## Philosophy

Write code that is obvious to the next person. Favor explicitness over cleverness.
Every abstraction should earn its keep. Prefer duplication over the wrong abstraction.
If a pattern requires a comment to explain, the pattern is wrong.

---

## Stack Decisions

| Layer | Choice | Rationale |
|-------|--------|-----------|
| Backend | Spring Boot 4.1.x, Java 25 LTS, Maven | Supported OSS line |
| Frontend | Vue 3.5.x (3.6 only when stable), Vite 8.x, TypeScript 6.0.x, Vitest 5, Pinia 4, Vue Router 5 | Composition API for scale, Vite for speed, Pinia over Vuex |
| Database | PostgreSQL 16 | JSONB, CTE, robust GIS extensions if needed later |
| Auth | JWT (stateless) | No session store, scales horizontally trivially |

Current code: Boot 4.1.4, Java 25, Vue 3.5.x, Vite 8, TypeScript 6.0.x, Vitest 5, Pinia 4, Vue Router 5.
Remaining: ADR 0010 quality items; TS 7 blocked by tooling. See
`docs/design/architecture.md` §6.
---

## Code Review Standards

Every PR is reviewed against these questions:

1. Does this change have a corresponding test (or justification why not)?
2. Are error states handled, not just the happy path?
3. Could this be simpler? Is the abstraction paying for itself?
4. Are there any security implications (new endpoint, user data exposure)?
5. Are there any performance implications (N+1, missing index, large payloads)?
6. Does the frontend handle loading, empty, error, and edge case states?

If any answer raises a flag, the PR is not merged.

---

## Workflow

```bash
# Local development (hot reload frontend + backend)
docker compose --env-file stack_my_settings -f docker-compose.yml -f docker-compose.dev.yml up --build

# Full-stack production-like images
docker compose --env-file stack_my_settings up --build

# Run backend tests
cd backend/localadvisor && ./mvnw verify

# Run frontend checks and tests (CI target adds lint:check/test:unit:ci, ADR 0007)
cd frontend && npm run type-check && npm run test:unit -- --run

# Build and verify Docker images
docker compose --env-file stack_my_settings build

# Prepare and publish a release (bump via MR, then tag the merged commit)
./scripts/release.sh bump patch --push
# open and merge the release/vX.Y.Z MR
git switch master && git pull --ff-only
./scripts/release.sh release --push

# Deploy preprod / prod (deploy/<env>.conf + deploy/<env>.env)
./scripts/release.sh deploy preprod --check
./scripts/release.sh deploy preprod
```

Before pushing, verify: `docker compose --env-file stack_my_settings up --build` succeeds.
After pushing, verify tests and Gitleaks pass (ADR 0007: backend verify, frontend checks). Docker
build and Trivy scans run automatically on release tags and can be triggered manually otherwise.

---

## Checklist

- [ ] Feature has tests (unit + integration where applicable)
- [ ] Docker compose build succeeds
- [ ] No secrets in code
- [ ] No `any` in TypeScript, no `@SuppressWarnings` in Java
- [ ] API changes documented (or issue/PR description updated)
- [ ] Database migration has a documented rollback/compensation strategy (Flyway CE is forward-only)
- [ ] PR reviewed and green
