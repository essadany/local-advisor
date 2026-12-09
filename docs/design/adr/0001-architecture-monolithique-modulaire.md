# ADR 0001 — Architecture monolithique modulaire

- **Statut** : Accepté
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

LocalAdvisor est une application collaborative de taille moyenne (cadrage : ~10k utilisateurs, 10k lieux importés via API/CSV + ajouts utilisateurs, 5k avis, ~6 lectures/s en pic). L'équipe est réduite et le dépôt contient un backend Spring Boot, un frontend Vue et PostgreSQL orchestrés par Docker Compose.

## Décision

Adopter un **monolithe modulaire** Spring Boot (packages par domaine : `auth`, `places`, `categories`, `reviews`, `images`, `favorites`, `users`) plutôt que des microservices.

## Conséquences

### Positives
- Déploiement et observabilité simples (un seul service applicatif).
- Transactions locales ACID simples.
- Faible coût opérationnel et cognitif.

### Négatives / risques
- Frontières de modules à maintenir par discipline (pas d'isolation runtime).
- Montée en charge horizontale moins granulaire qu'en microservices.

## Déclencheurs de réévaluation

- Besoin d'un déploiement indépendant par domaine avec équipes séparées.
- Charge soutenue incompatible avec une seule instance applicative **après** optimisation (pagination, index, cache).
- Contrainte réglementaire imposant une isolation forte d'un domaine.

## Références

- `docs/design/cadrage.md`
- `docs/design/c4-niveau2-conteneurs.html`
