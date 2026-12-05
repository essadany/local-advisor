# ADR 0007 — Stratégie de tests et CI

- **Statut** : Proposé (bloquant Phase 1)
- **Date** : 2026-11-29
- **Décideurs** : Équipe LocalAdvisor

## Contexte

Les tests actuels sont insuffisants et il n'y a pas de CI. La cible est **GitLab CI/CD**, avec runner self-hosted possible pour maîtriser les minutes.

## Décision

Adopter une CI GitLab bloquante. Pyramide, cas de sécurité et commandes sont détaillés dans [`strategie-tests.md`](../strategie-tests.md).

## CI minimale (bloquante) — GitLab CI/CD

Le pipeline `.gitlab-ci.yml` couvre :

1. **backend** : `./mvnw -B verify` (unit + intégration Testcontainers).
2. **frontend** : `npm ci`, `npm run lint:check`, `npm run type-check`, `npm run test:unit:ci`, `npm run build`.
3. **docker** : `docker compose --env-file stack_my_settings.example build` ou build image CI sans secrets réels.
4. **security** : scan dépendances/images (Trivy/équivalent), détection secrets (Gitleaks).

Règles :
- Merge request bloquée si pipeline rouge.
- Variables/secrets dans GitLab CI/CD masked/protected, jamais dans le dépôt/image.
- Runner : GitLab.com shared runners (minutes gratuites) d'abord ; sinon runner Docker **léger** self-hosted sur les VM AMD micro Always Free (1 Go chacune), jamais sur l'A1 pendant que l'app sert le trafic.
- Registry : GitLab Container Registry pour images taguées par SHA.

## Ajustements requis

- Ajouter scripts frontend `lint:check` (sans `--fix`) et `test:unit:ci` (`vitest run`).
- Ajouter Actuator/Flyway/Testcontainers selon les ADR correspondants.
- Supprimer placeholders de test au profit de cas métier/sécurité.
- Ajouter `.gitlab-ci.yml` et `.env.example`/`stack_my_settings.example` CI-safe.

## Conséquences

- PR/MR bloquée si tests/CI échouent.
- Temps CI initial plus élevé mais défauts détectés avant merge.
- Runner self-hosted réduit la dépendance aux minutes, mais ajoute de la maintenance et consomme l'enveloppe Always Free (2 OCPU / 12 Go + micros) : le placer sur les micros AMD.

## Déclencheurs de réévaluation

- Temps CI excessif, besoin de tests performance/charge, quota runner insuffisant, ou montée équipe.
