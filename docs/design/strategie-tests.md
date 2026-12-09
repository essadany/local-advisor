# Stratégie de tests — LocalAdvisor

> Alignée sur `AGENTS.md` et ADR 0007.

## 1. Pyramide cible

| Niveau | Outil | Cible | PR |
|---|---|---|---:|
| Unitaires backend | JUnit 5, Mockito | services, authz, mapping DTO, validation | Oui |
| Intégration backend | Spring Boot Test + Testcontainers PostgreSQL | API, sécurité, Flyway, contraintes DB | Oui endpoints critiques |
| Unitaires frontend | Vitest, Vue Test Utils | stores, composables, composants | Oui |
| Contrat | OpenAPI / MockMvc / schema checks | compatibilité API, enveloppe erreur | Oui si API change |
| E2E | Playwright (cible) ; Cypress actuel | smoke parcours critiques | Critique |

## 2. Cas minimum

### Auth & sécurité
- register ok / email dupliqué 409 / validation 400.
- login ok / mauvais mot de passe 401.
- token absent 401, token invalide/expiré 401.
- IDOR: user A modifie/supprime ressource user B -> 403.
- admin endpoint: USER -> 403, ADMIN -> 2xx.

### Données/API
- CRUD nominal + 404.
- validation DTO (`@Valid`, bornes, URL https).
- pagination (`page,size,sort`) bornée et stable.
- contraintes DB: unique favorite, FK not null, category unique.
- `Place.ratingAvg`/`ratingCount` dérivés des avis (si règle retenue).

### Frontend
- auth store/composable: login/logout/register/erreur.
- garde route: redirect non authentifié.
- vues distantes: loading/empty/error/success.
- client API: parse enveloppe erreur.

## 3. Commandes CI cibles

Pipeline détaillé et règles de blocage : `adr/0007-strategie-tests-ci.md`. Commandes clés :

```bash
cd backend/localadvisor && ./mvnw -B verify
cd frontend && npm ci && npm run lint:check && npm run type-check && npm run test:unit:ci && npm run build
docker compose --env-file stack_my_settings.example build
```

## 4. Critères de sortie

- Toute PR logique a un test ou justification écrite.
- Bug corrigé = test de non-régression.
- CI bloquante; pas de merge sur rouge.
