# Contrat API — LocalAdvisor

> Cible contractuelle. L'implémentation actuelle doit converger vers ce contrat.
> Toute divergence est soit un bug, soit une mise à jour explicite de ce document + OpenAPI.

## 1. Conventions globales

| Règle | Valeur cible |
|---|---|
| Base path | `/api/v1` |
| Format | JSON UTF-8, `Content-Type: application/json` |
| Auth | `Authorization: Bearer <jwt>` pour les routes protégées |
| Dates | ISO-8601 UTC (`2026-11-14T12:00:00Z`) |
| IDs | UUIDv7 (décidé : PK `id` UUID pour toutes les entités, généré côté application) |
| Pagination | `page` 0-based, `size` borné (défaut 20, max 100), `sort=field,asc/desc` whitelisté |
| Erreur | enveloppe `error` unique |
| Identité | dérivée du JWT pour actions "moi-même" |

### Réponse paginée (cible)

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "sort": "createdAt,desc"
}
```

### Enveloppe d'erreur

```json
{
  "error": {
    "status": 403,
    "code": "forbidden",
    "message": "You cannot modify this resource",
    "path": "/api/v1/reviews/42",
    "retryable": false,
    "timestamp": "2026-11-14T12:00:00Z"
  }
}
```

Codes standard : `validation_failed`, `bad_request`, `unauthorized`, `forbidden`, `not_found`, `conflict`, `rate_limited`, `internal_error`.

## 2. Matrice endpoints (cible Phase 1)

| Méthode | Chemin | Auth | Rôle/Propriété | Succès | Notes |
|---|---|---:|---|---:|---|
| POST | `/auth/register` | Non | public | 201 | DTO; pas de password en réponse |
| POST | `/auth/login` | Non | public | 200 | `{token,tokenType,expiresIn}` cible |
| GET | `/categories` | Non | public | 200 | paginé |
| POST | `/categories` | Oui | ADMIN | 201 | 409 si nom unique |
| GET | `/categories/{id}` | Non | public | 200 | 404 si absent |
| PUT | `/categories/{id}` | Oui | ADMIN | 200 | DTO validé |
| DELETE | `/categories/{id}` | Oui | ADMIN | 204 | 409 si lieux liés, ou règle documentée |
| GET | `/categories/{id}/places` | Non | public | 200 | paginé |
| GET | `/places` | Non | public | 200 | filtres `categoryId`,`q`,`city`,`country`; paginé |
| POST | `/places` | Oui | USER | 201 | `Location`; `createdBy` = JWT |
| GET | `/places/{id}` | Non | public | 200 | DTO détail + `ratingAvg`/`ratingCount` |
| PUT | `/places/{id}` | Oui | propriétaire ou ADMIN | 200 | DTO; pas d'identité client |
| DELETE | `/places/{id}` | Oui | propriétaire ou ADMIN | 204 | politique cascade documentée |
| GET | `/reviews` | Non | public | 200 | filtres `placeId`,`userId`; paginé |
| POST | `/reviews` | Oui | USER soi-même | 201 | `userId` ignoré/rejeté; pris du JWT |
| PUT | `/reviews/{id}` | Oui | propriétaire | 200 | 403 si autre utilisateur |
| DELETE | `/reviews/{id}` | Oui | propriétaire ou ADMIN | 204 | 403 si non autorisé |
| GET | `/images` | Non | public | 200 | filtres `placeId`,`userId`; paginé |
| POST | `/images` | Oui | USER soi-même | 201 | URL https validée; `userId` du JWT |
| DELETE | `/images/{id}` | Oui | propriétaire ou ADMIN | 204 | 403 |
| GET | `/users/me` | Oui | soi-même | 200 | DTO sans password |
| GET | `/users/{id}` | Oui | soi-même ou ADMIN | 200 | 403/404 selon politique; pas d'énumération |
| PUT | `/users/{id}` | Oui | soi-même (champs limités) / ADMIN | 200 | email/role/password via flows dédiés |
| DELETE | `/users/{id}` | Oui | soi-même ou ADMIN | 204 | anonymisation/suppression documentée |
| GET | `/users/me/favorites` | Oui | soi-même | 200 | paginé; remplace `/{userId}/favorites` |
| POST | `/users/me/favorites` | Oui | soi-même | 201 | 409 si doublon; corps `{placeId}` |
| DELETE | `/users/me/favorites/{placeId}` | Oui | soi-même | 204 | 204 idempotent ou 404 (à trancher, défaut 204) |

Endpoints admin optionnels (seulement si besoin confirmé) : `GET /users` paginé ADMIN.

## 3. Règles de conception

- **DTO only** : jamais d'entité JPA en entrée/sortie.
- **Validation** : Bean Validation sur tous les DTO mutants; tailles max; URL https; note d'avis 1..5; note agrégée d'un lieu 0..5.
- **AuthZ** : identité JWT; règles ADR 0003; tests 401/403/404.
- **Idempotence** : `DELETE favorite` idempotent recommandé; `POST favorite` retourne 409 ou 200 idempotent selon implémentation (documenter). `Idempotency-Key` pour opérations à effet financier futur.
- **Erreurs** : mapper `AccessDeniedException` en 403; JWT invalide/expiré en 401; validation 400.
- **Compatibilité** : ajout champ non cassant; suppression/renommage cassant = dépréciation/version.

### Formes DTO (step-03, implémenté)

- `CategoryResponse`: `{id,name,description,icon}`
- `PlaceResponse`: `{id,name,address,city,country,website,phone,zip,description,ratingAvg,ratingCount,category:{id,name,description,icon},createdAt,updatedAt}`
- `ReviewResponse`: `{id,placeId,author:{id,name},content,rating,createdAt,updatedAt}` (pas d'objet User complet)
- `ImageResponse`: `{id,url,placeId,userId,createdAt}`
- `UserResponse`: `{id,name,email,role,createdAt,updatedAt}` (jamais de password)
- Mutations : `PlaceRequest` (`categoryId`), `ReviewRequest` (`placeId,content,rating`, user pris du JWT), `ImageRequest` (`placeId,imageUrl`, user pris du JWT), `FavoriteRequest` (`placeId`).

## 4. Écarts actuels connus

- Pagination/filtres implémentés sur `GET /places` (`page,size,sort` whitelisté, `categoryId,q,city,country`); autres listes encore en tableau simple.
- `/users/{userId}/favorites` conservé pour compat mais protégé (self/admin) ; préférer `/users/me/favorites`.
- OpenAPI généré par springdoc et smoke-testé (`/v3/api-docs`) ; documente required/nullable, statuts 201/204 et endpoints publics sans bearer ; pas encore publié en CI.
- Types TS générés depuis OpenAPI (`npm run api:spec && npm run api:types`, `@hey-api/openapi-ts`) ; stores/composants appellent directement le SDK (`src/api/generated`) via le client configuré dans `src/api/client.ts` (auth + erreurs normalisées).
- Tests contrat 401/403/404 couverts pour places ; à étendre reviews/images/users.

## 5. Plan de migration

1. [x] DTO request/response + validation + OpenAPI (springdoc).
2. [x] Pagination (`page,size,sort`) sur `GET /places` ; généralisation aux autres listes à faire.
3. [x] Endpoints `/users/me/favorites`; anciens gardés avec garde d'identité (dépréciation à documenter).
4. [x] Rejeter `userId` client sur reviews/images (identité JWT).
5. [x] Mettre à jour frontend restant (PlaceDetails) et tests contrat 401/403/404 (places).
