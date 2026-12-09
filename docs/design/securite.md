# Sécurité — LocalAdvisor

Document de référence à mettre à jour lors de toute modification d'authentification, d'endpoint, de données ou d'infrastructure.

## 1. Objectifs

- Protéger les comptes et données personnelles.
- Empêcher les accès, modifications et suppressions non autorisées.
- Garantir l'intégrité des avis, favoris, images et lieux.
- Ne jamais exposer les secrets dans le code ou les logs.

## 2. État actuel (constaté)

| Contrôle | État | Preuve / note |
|---|---|---|
| Mots de passe BCrypt | OK | `AuthController`, `PasswordEncoder` |
| JWT stateless HS256 | OK | `JwtUtil`, `JwtFilter` |
| Écriture authentifiée | Partiel | Requise hors routes GET publiques |
| Rôles | **Manquant** | `ADMIN` non appliqué |
| Propriété des ressources | **Manquant** | `userId` accepté du body/URL |
| Validation des entrées | Partiel | DTO présents, pas partout (`Review`) |
| CORS / headers | À vérifier | Aucune politique explicite |
| Anti-bruteforce | **Manquant** | Login/register exposés |
| Actuator | **Manquant** | Aucun endpoint sécurisé |
| Scan dépendances/images | **Manquant** | Aucun scan CI |
| Secrets | OK actuel | Fichier ignoré ; placeholders seulement dans l'exemple |

## 3. Matrice d'autorisation cible

Voir [ADR autorisation et propriété](adr/0003-autorisation-et-propriete-ressource.md). Comparatif ACL / OPA / Keycloak / RLS et justification du choix : [alternatives d'autorisation](adr/0003-autorisation-et-propriete-ressource.md#alt-authz).

- Identité obtenue depuis le `SecurityContext`, jamais depuis le client.
- `401` sans authentification, `403` sans autorisation, `404` si la ressource est absente.
- Endpoints administratifs protégés par `hasRole('ADMIN')`.

## 4. Menaces prioritaires

| Menace | Impact | Mitigation cible | Vérification |
|---|---|---|---|
| IDOR/BOLA | Élevé | Contrôle serveur de propriété ; aucun `userId` client | Tests 403/404 |
| Brute force | Moyen | Limitation IP/compte, backoff, `429` avec `Retry-After` | Tests anti-bruteforce |
| Secret JWT faible ou commité | Élevé | Secret fort, secret manager, rotation | Scan secrets |
| JWT invalide/expiré | Moyen | Filtre et handler retournant une `401` propre | Tests authentification |
| Injection SQL | Moyen | JPA paramétré ; aucune concaténation SQL | Revue et SAST |
| XSS stockée | Moyen | Validation, encodage de sortie et CSP | Tests frontend |
| Exposition de données | Moyen | Réponses DTO ; pas de listing utilisateur public | Tests contrat |
| Dépendance vulnérable | Moyen | Scan CI et mises à jour | CI bloquante |
| Mauvaise configuration | Moyen | Profils adaptés, SQL debug désactivé, Actuator limité | Tests config |

## 5. Exigences de mise en œuvre

### Backend
- Utiliser des DTO request/response, jamais une entité JPA comme entrée sensible.
- Valider les entrées mutantes avec `@Valid`.
- Appliquer `@PreAuthorize` ou une garde centralisée.
- Mapper `AccessDeniedException` vers `403` et les échecs d'authentification/JWT vers `401`.
- Ne jamais journaliser mot de passe, JWT, secret ou payload sensible.

### Frontend
- Limiter le stockage au token nécessaire ; le localStorage reste vulnérable aux XSS.
- Ne jamais considérer un flag local comme une autorisation.
- Afficher des erreurs génériques et exclure les secrets des logs.

### Infra
- Exiger HTTPS hors développement local.
- Activer les headers HSTS, nosniff, CSP, `frame-ancestors`, Referrer-Policy et anti-framing.
- Restreindre les probes et Actuator ; garder les détails sensibles désactivés.
- Chiffrer et restreindre les sauvegardes.
- Masquer/protéger les variables CI, durcir runners/images et scanner secrets, dépendances et images.

## 6. Choix d'authentification

Conserver **JWT applicatif + Spring Security** en phase 1. Migrer vers Keycloak/OIDC uniquement pour des besoins réels de SSO, MFA, multi-clients ou RBAC avancé.

Comparatif Keycloak / Spring Authorization Server / Clerk / Better Auth, coûts et fit stack : voir [ADR authentification](adr/0002-authentification-jwt-stateless.md#alt-auth). En résumé : Keycloak = meilleur self-hosted mais ~1,25–2 Go de RAM ; Clerk = SaaS gratuit ≤ 50 000 MRU mais données hors OCI ; Better Auth = TypeScript uniquement, incompatible avec un backend Spring Boot sans service Node séparé.

Voir aussi [ADR autorisation](adr/0003-autorisation-et-propriete-ressource.md).

## 7. Checklist PR

- [ ] Nouveaux endpoints testés pour `401`, `403` et `404`.
- [ ] Identifiants utilisateur vérifiés côté serveur.
- [ ] Entrées validées et sorties exposées via DTO.
- [ ] Aucun secret/token dans le code, les logs ou les tests.
- [ ] Aucun détail interne ou stacktrace dans les erreurs.
- [ ] Scans CI de secrets et dépendances à jour.
