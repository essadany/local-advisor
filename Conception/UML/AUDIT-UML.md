# Audit des diagrammes UML — LocalAdvisor

> Audit du 14/11/2026, réalisé depuis `backend/localadvisor` et `frontend/src` (source de vérité). Les anciens PNG n'étant pas inspectables, les diagrammes ont été reconstruits en PlantUML.

---

## 1. Livrables existants

| Fichier | Type | Format | Problème principal |
|---|---|---|---|
| `use case diagram-2025-03-11-134228.png` | Cas d'utilisation | PNG | Non versionnable, non modifiable, non diffable |
| `class diagram-2025-03-11-155413.png` | Classes | PNG | Idem ; aucun fichier source associé |
| `sequence diagram-2025-03-11-134316.png` | Séquence | PNG | Un seul scénario, non identifiable |

**Correction :** les sources `.puml` versionnées remplacent les PNG comme référence (voir `README.md`). Les anciens exports sont conservés temporairement comme historique.

---

## 2. Écarts fonctionnels (cas d'utilisation)

| Fonction attendue (README / UI) | Réalité du code | Statut |
|---|---|---|
| Inscription / connexion | `AuthController`, JWT | Implémenté |
| CRUD lieux | `PlaceController` + `PlaceService` | Implémenté |
| CRUD catégories | `CategoryController` + `CategoryService` | Implémenté |
| CRUD avis | `ReviewController` + `ReviewService` | Implémenté |
| CRUD images | `ImageController` + `ImageService` | Implémenté (URL seulement) |
| Favoris | `FavoriteController` + `FavoriteService` | Implémenté |
| Profil utilisateur | `UserController` (`/users/me`) | Partiel |
| Rôle ADMIN / modération | `Role.ADMIN` existe, aucune règle `hasRole` | **Non implémenté** |
| Notifications sur les nouveaux avis | Aucun code back ni front | **Non implémenté** |
| Carte interactive | Aucun code back ni front | **Non implémenté** |
| Recherche multicritères | Filtrage **côté frontend uniquement**, `GET /places` renvoie tout | Partiel |
| Suggestion de catégorie | Modale frontend, aucun endpoint | **Non implémenté** |
| Upload de fichiers image | Seule une URL est stockée en base | **Non implémenté** |
| Moyenne des notes d'un lieu | `Place.rating` saisi manuellement, pas calculé depuis les avis | Écart de conception |

> Les cas d'utilisation non implémentés sont représentés en pointillés dans `cas-utilisation.puml`.
> Ils ne doivent pas être présentés comme livrés.

---

## 3. Écarts du diagramme de classes

| Élément | Réalité du code | Correction dans le diagramme |
|---|---|---|
| `Favorite` | Classe d'association `User` ↔ `Place` avec `dateAdded` | Modélisée comme entité porteuse de l'association |
| `Role` | Énumération `USER`, `ADMIN` | Représentée comme énumération |
| `Category.name` | `unique = true, nullable = false` | Contrainte indiquée |
| `User.email` | `unique = true` | Contrainte indiquée |
| `Place.category` | `@JoinColumn(nullable = false)` | Cardinalité `1..*` côté catégorie |
| `Image.place` / `Image.user` | `nullable = false` | Cardinalités `1..*` |
| `Review.user` / `Review.place` | `@JoinColumn` sans `nullable = false` | **Anomalie** : intégrité non garantie |
| `Favorite (user, place)` | Aucune contrainte d'unicité en base | **Anomalie** : doublons possibles hors service |
| `Category.Icon` | Champ Java `Icon` (majuscule) | Incohérence de nommage, exposé `icon` en JSON |
| `Place.rating` | Champ persisté, borné 0..5, non dérivé | Ne pas le dessiner comme un agrégat d'avis |
| `User.password` | `WRITE_ONLY`, jamais sérialisé | Indiqué comme non exposé |

---

## 4. Écarts de sécurité et de conception (impactant les séquences)

1. **Aucune autorisation par rôle.** `SecurityConfig` n'utilise jamais `hasRole("ADMIN")`.
   Le rôle `ADMIN` est donc décoratif.
2. **Aucun contrôle de propriété.** Un utilisateur authentifié peut modifier/supprimer les lieux,
   avis et images des autres. Seule l'authentification est vérifiée, pas l'autorisation.
3. **Usurpation possible sur les écritures.** `POST /reviews` lit `user.id` dans le corps,
   `POST /images` lit `userId` dans le corps, et `POST /users/{userId}/favorites` lit `userId`
   dans l'URL : aucun n'est comparé au principal authentifié.
4. **JWT sans révocation.** Token stateless, durée `app.token-duration` (2 h par défaut),
   pas de refresh token, pas de logout côté serveur.
5. **Pas de migrations versionnées.** `spring.jpa.hibernate.ddl-auto=update` : le schéma évolue
   implicitement, non réversible.
6. **`spring.jpa.show-sql=true`** activé en configuration par défaut.
7. **Secrets de développement** dans `stack_my_settings` (`change_me`, `change_me_too`).
8. **Aucune pagination.** Tous les `findAll()` renvoient la table entière.

> Ces points sont des constats d'audit, pas des corrections automatiques. Ils sont à traiter dans
> des tickets dédiés et à refléter dans les diagrammes de séquence (notes explicites).

---

## 5. Diagrammes régénérés

Fichiers et commandes de génération : voir [`README.md`](README.md).

---

## 6. Recommandations prioritaires

1. **Sécurité** : authz propriétaire/rôle sur toutes les écritures ; identité issue du JWT ; tests 401/403/404/IDOR.
2. **Contrat API** : DTO request/response, `@Valid`, pagination, enveloppe erreur complète, OpenAPI.
3. **Intégrité** : unique `(user_id, place_id)` favorites ; `nullable = false` sur `reviews.user_id/place_id` ; indexes FK/filtres ; `Place.rating` dérivé.
4. **Migrations** : Flyway baseline + `ddl-auto=validate`.
5. **Exploitation** : Actuator liveness/readiness, healthcheck Docker/Compose corrigé, logs JSON + requestId.
6. **Qualité** : CI bloquante (backend verify, frontend lint:check/type-check/test:unit:ci/build, scan, docker build).

## 7. Alignement conception

- Cibles : ADR 0002–0010 et les documents contrat API, sécurité, tests et observabilité dans `docs/design/`.
- Synchroniser les `.puml` avec l'implémentation (authz, DTO, favoris `/me`, rating et Actuator représenté).
