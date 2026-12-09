# ADR 0005 — Contrat API, DTO et documentation

- **Statut** : Proposé (bloquant Phase 1)
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

L'API est REST sous `/api/v1` avec une enveloppe d'erreur cohérente, mais certaines réponses exposent des entités JPA, des entrées non validées et la documentation est manuelle.

## Décision

Adopter le contrat détaillé dans [`contrat-api.md`](../contrat-api.md) : OpenAPI, DTO validés, pagination stable, enveloppe d'erreur commune et identité issue du JWT. Les routes restent sous `/api/v1` ; les changements incompatibles doivent être versionnés ou dépréciés.

## Dépréciation / compatibilité

| Changement | Type | Stratégie |
|---|---|---|
| Ajout champ réponse | Non cassant | Documenter, optionnel côté client |
| Suppression `userId` body/path | Cassant | Dual support court (lecture/ignore) uniquement si nécessaire, puis suppression en version majeure ou fenêtre de dépréciation annoncée |
| Pagination ajoutée sur liste | Potentiellement cassant | Introduire endpoint paginé, conserver ancien temporairement ou versionner ; préférer migration client coordonnée en phase pré-prod |
| Changement code/statut erreur | Cassant pour clients stricts | Documenter dans OpenAPI + changelog API |

## Conséquences

### Positives
- Contrat stable pour frontend/tests/clients.
- Moins de couplage persistence/API.
- Revue de compatibilité facilitée.

### Négatives / risques
- Travail de mapping DTO et adaptation frontend.
- Discipline de mise à jour de doc/OpenAPI à chaque PR.

## Déclencheurs de réévaluation

- Clients externes publics, SDK, ou compatibilité long terme forte.

## Références

- `docs/design/contrat-api.md`
- `backend/localadvisor/src/main/java/.../exception/GlobalExceptionHandler.java`
