# ADR 0004 — Persistance PostgreSQL et migrations versionnées

- **Statut** : Proposé (bloquant Phase 1)
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

Le projet utilise PostgreSQL 16 avec Spring Data JPA/Hibernate. Actuellement `spring.jpa.hibernate.ddl-auto=update`, ce qui rend l'évolution du schéma implicite, non auditée et difficilement réversible.

## Décision

- Conserver **PostgreSQL 16** comme base principale.
- Introduire **Flyway** pour les migrations versionnées.
- Passer `ddl-auto` à `validate` en dev/test/CI ; `none` ou `validate` en prod selon politique de déploiement (jamais `update/create-drop` hors tests locaux jetables).
- Chaque migration a une stratégie de rollback/compensation documentée dans la PR.

**Pourquoi Flyway** : OSS Apache-2.0, intégration Spring Boot/Maven/Testcontainers/CI, migrations
SQL simples et relisibles, sans serveur supplémentaire (donc 0 € sur l'Always Free). **Liquibase**
(OSS) reste l'alternative si rollback natif/undo, changelogs multi-DB ou XML/YAML deviennent
nécessaires ; Flyway Community est forward-only (rollback = sauvegarde/compensation).

## Modèle de données cible (Phase 1)

| Sujet | Décision cible | Rationale |
|---|---|---|
| `favorites(user_id, place_id)` | contrainte unique + index | empêche doublons, rend add-favorite idempotent/409 clair |
| `reviews.user_id`, `reviews.place_id` | `NOT NULL` | avis orphelin interdit |
| `images.user_id`, `images.place_id` | `NOT NULL` (déjà) | conserver |
| `places.category_id` | `NOT NULL` (déjà) | conserver |
| FK indexes | index explicites sur FK/colonnes de filtre | évite scans à mesure que le volume croît |
| `Place.ratingAvg` / `Place.ratingCount` | champs dérivés/matérialisés, pas saisie client arbitraire | source de vérité = avis ; recalcul à la mutation ou vue matérialisée |
| `Place.createdBy` | à ajouter si règle propriétaire retenue | nécessaire pour ADR 0003 |
| longueurs/champs | limites explicites (`name`, `email`, `url`, `content`) | intégrité + protection DoS payload |

## Stratégie de migration

1. `V1__baseline_schema.sql` : schéma cible après l'étape modèle de domaine (baseline versionnée).
2. Migrations incrémentales petites et compensables quand possible (Flyway CE n'a pas d'undo natif).
3. Migrations destructives en deux temps (expand/contract).
4. Testcontainers en CI exécute toutes les migrations depuis base vide.
5. Sauvegarde avant migration prod ; rollback = restauration/compensation documentée.

> **Base existante non vide** : `baseline-on-migrate=true` avec `baseline-version=1` (défaut) marque V1 comme déjà appliquée et la saute. Pour rejouer V1, recréer la base de dev ou fixer `spring.flyway.baseline-version=0`.

## Conséquences

### Positives
- Schéma reproductible, auditable, revue en PR.
- Contraintes/index explicites alignés avec les cas d'usage.

### Négatives / risques
- Effort initial de baseline/nettoyage données orphelines.
- Recalcul `Place.ratingAvg`/`ratingCount` à définir soigneusement.

## Déclencheurs de réévaluation

- Besoin de recherche full-text, partitionnement, CQRS, ou charge écriture élevée.

## Références

- `backend/localadvisor/src/main/resources/application.properties`
- `Conception/UML/diagramme-classes.puml`
- `docs/design/contrat-api.md`
