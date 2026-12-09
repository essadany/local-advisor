# ADR 0009 — Configuration, secrets et profils

- **Statut** : Proposé (bloquant Phase 1)
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

La configuration repose sur variables d'environnement, ce qui est positif. Mais `show-sql=true`, pas de profils explicites, un healthcheck invalide, et des secrets placeholders existent dans les fichiers d'exemple.

## Décision

- **12-Factor Config** : toute config dépendant de l'environnement via env vars / secrets manager.
- **Profils** : `dev`, `test`, `prod`.
- **Dev** : logs lisibles, SQL debug optionnel localement uniquement.
- **Test/CI** : Testcontainers, config isolée, pas de secrets réels.
- **Prod** : `show-sql=false`, logs JSON, Actuator limité, erreurs sans fuite interne, HTTPS en frontal.
- **Secrets** : jamais en dépôt ; `stack_my_settings.example` avec placeholders non sensibles ; rotation JWT/DB documentée.
- **Fail-fast** : démarrage échoue si `DB_URL`, `DB_PASSWORD`, `JWT_SECRET` absents/invalides.

## Paramètres minimaux à externaliser

| Paramètre | Dev | Test | Prod |
|---|---|---|---|
| `spring.jpa.hibernate.ddl-auto` | `validate` après Flyway | `validate` | `validate/none` |
| `spring.jpa.show-sql` | optionnel | false | false |
| Actuator details | limité | limité | jamais sensibles |
| CORS origins | localhost | test | domaines explicites |
| JWT expiration | courte configurable | courte | selon politique |

## Conséquences

- Ajout de `application-dev/test/prod`.
- Docker Compose dev séparé des hypothèses prod.
- Documentation rotation secrets requise.

## Déclencheurs de réévaluation

- Déploiement cloud, secret manager, multi-environnement, conformité.
