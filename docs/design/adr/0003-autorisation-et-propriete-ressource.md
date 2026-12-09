# ADR 0003 — Autorisation et propriété des ressources

- **Statut** : Proposé (bloquant Phase 1)
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

L'audit montre que les écritures exigent une authentification, mais **pas de contrôle de propriété**. Certains endpoints acceptent `userId` dans le corps ou l'URL, ce qui permet une usurpation/IDOR/BOLA.

## Décision

Mettre en place une autorisation explicite, testée et centralisée.

1. **Identité source** : l'utilisateur courant provient du `SecurityContext` (JWT), jamais du corps de requête, du chemin ou d'un paramètre pour les actions "moi-même".
2. **Propriété** : un `USER` ne peut modifier/supprimer que ses propres avis, images, favoris et profil.
3. **Administration** : le rôle `ADMIN` est conservé pour la modération/catalogue. Tant qu'aucun flux admin n'existe, aucun endpoint admin n'est exposé sans règle `hasRole('ADMIN')`; un seed/procédure de création admin doit être documenté avant activation.
4. **Réponses** : `401` non authentifié, `403` authentifié sans droit, `404` ressource absente. Pour les ressources utilisateur sensibles, préférer `404` ou `403` de façon cohérente et documentée afin d'éviter la fuite d'existence.
5. **Défense en profondeur** : vérifier l'autorisation au niveau service/méthode (`@PreAuthorize` ou garde explicite), pas uniquement par filtrage UI ou route frontend.

## Matrice cible (Phase 1)

| Ressource | Lecture | Création | Modification | Suppression | Règle |
|---|---|---|---|---|---|
| Category | Publique | ADMIN | ADMIN | ADMIN | Catalogue maîtrisé ; écriture USER hors périmètre |
| Place | Publique | USER authentifié | propriétaire ou ADMIN | propriétaire ou ADMIN | Propriétaire = créateur (champ à ajouter si absent) |
| Review | Publique | USER soi-même | propriétaire | propriétaire ou ADMIN | `userId` body ignoré/rejeté |
| Image | Publique | USER soi-même | n/a | propriétaire ou ADMIN | URL validée ; upload séparé ADR 0008 |
| Favorite | soi-même ou ADMIN | soi-même | n/a | soi-même | `userId` chemin doit matcher l'identité ou ADMIN |
| User | `/users/me` soi-même ; `/users/{id}` soi-même ou ADMIN | `/auth/register` public | soi-même champs limités ; ADMIN champs admin | soi-même ou ADMIN | Pas de liste publique de tous les users |

> Hypothèse Phase 1 : `Place` reçoit un propriétaire (`createdBy`). Si le produit préfère des lieux communautaires éditables, cette règle devra faire l'objet d'un ADR amendé.

## Contrat API impacté

- Supprimer `userId` des bodies `POST /reviews`, `POST /images`.
- Remplacer `/users/{userId}/favorites` par `/users/me/favorites` (cible) ; conserver l'ancien chemin temporairement seulement avec contrôle strict d'identité et plan de dépréciation.
- Ne pas exposer `GET /users` sans besoin admin explicite.

## Conséquences

- Changement de contrat API et de clients frontend.
- Ajout de tests de sécurité systématiques (401/403/404/IDOR).
- Mise à jour OpenAPI, C4, UML séquences.

<a id="alt-authz" name="alt-authz"></a>

## Alternatives d'autorisation (contexte)

| Option | Modèle | Fit stack | Complexité / coût | Quand l'envisager |
|---|---|---|---|---|
| **Spring Security + ownership en service** (cible) | RBAC grossier + propriété | Natif | Faible | Phase 1 : owner-or-admin |
| Spring Security ACL / `PermissionEvaluator` | ACL par objet en base | Natif | Élevée (schéma, cache, tests) | Partage fin par objet |
| Keycloak Authorization Services | RBAC/ABAC centralisé, UMA | Couplé à Keycloak | Élevée + appels réseau | Déjà Keycloak et politiques centralisées |
| OPA / Cedar / Casbin | Policy-as-code externe | Polyglotte | Élevée (service, latence, ops) | Plusieurs services/langages, conformité |
| PostgreSQL RLS | Politiques de lignes | DB | Moyenne (rôles/session, migrations) | Multi-tenant, défense en profondeur |
| Filtrage requêtes (Specifications) | Scoping par propriétaire | Natif | Faible | Complément, jamais seul contrôle |

**Recommandation** : Spring Security + ownership explicite en service.

- Activer `@EnableMethodSecurity` et appliquer `@PreAuthorize("hasRole('ADMIN')")` aux routes/méthodes admin.
- L'identité vient du `SecurityContext`; l'ownership est vérifié dans le service, jamais dans le contrôleur ni le frontend.
- Centraliser les règles dans un `AuthorizationService` testé (401/403/404/IDOR).
- ACL, OPA/Cedar/Casbin et l'authz Keycloak sont surdimensionnés pour un monolithe à deux rôles; RLS reste une option de défense en profondeur si le multi-tenant arrive.

## Déclencheurs de réévaluation

- Modération avancée, multi-tenancy, organisations, délégation de droits, SSO/MFA.

## Références

- `Conception/UML/AUDIT-UML.md`
- `docs/design/securite.md`
- `docs/design/contrat-api.md`
