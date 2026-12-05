# ADR 0002 — Authentification JWT stateless

- **Statut** : Accepté (avec réserves)
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

L'API doit authentifier les utilisateurs pour les opérations d'écriture. Le système est déployé en instance unique, sans fournisseur d'identité externe.

## Décision

Utiliser des **JWT HS256 stateless** émis par `/api/v1/auth/login` et `/api/v1/auth/register`, envoyés via `Authorization: Bearer <token>`, avec mot de passe haché BCrypt.

## Détails de sécurité

- **Expiration** : courte et configurable (`app.token-duration`), défaut 2h.
- **Claims minimaux** : `sub` (email/identité), `iat`, `exp`; éviter données sensibles.
- **Validation** : signature, expiration, format; erreurs mappées en `401`.
- **Secret** : fort, hors dépôt, chargé par env; rotation documentée (double secret ou fenêtre de rotation planifiée).
- **Logout** : client-side uniquement en Phase 1; documenter la limite.
- **Rate limiting** : login/register protégés contre bruteforce (voir ADR 0006/sécurité).

## Conséquences

### Positives
- Pas de stockage de session serveur.
- Simple à propager entre frontend et API.

### Négatives / risques
- Pas de révocation immédiate avant expiration.
- Pas de refresh token.
- Compromission secret = compromission des tokens signés.

## Actions requises

- Procédure de rotation `JWT_SECRET`.
- Évaluer refresh token/révocation si exigence produit.
- Ne jamais logguer token/secret.

<a id="alt-auth" name="alt-auth"></a>

## Alternatives IAM/AuthZ (contexte)

Comparatif des options envisageables (données vérifiées en décembre 2026). Le coût « Always Free » suppose l'usage de la VM Oracle 2 OCPU / 12 Go ; Clerk est gratuit mais hébergé hors OCI.

| Option | Type / licence | Coût | RAM / ops | Fit Spring + Vue | Données | Quand l'envisager |
|---|---|---|---|---|---|---|
| **JWT applicatif actuel** (Phase 1) | Maison, Spring Security | 0 € | Faible | Natif | VM OCI | 1 app, peu de rôles, équipe réduite |
| **Keycloak** | OSS Apache-2.0, self-hosted OIDC/SAML | 0 € | ~1,25–2 Go + PostgreSQL ; ops élevée | Spring OIDC + redirection Vue | VM OCI | SSO, MFA, LDAP/fédération, multi-apps, RBAC fin |
| **Spring Authorization Server** | OSS Apache-2.0, Java/Spring natif | 0 € | Faible/moyenne ; ops moyenne | Natif | VM OCI | OAuth2/OIDC maison sans la charge de Keycloak |
| **Clerk** | SaaS managé | Hobby gratuit ≤ 50 000 MRU/app ; MFA/SSO en Pro (~25 $/mois) | Faible ; ops quasi nulles | SDK officiel `@clerk/vue` | Hors OCI (cloud Clerk) | Auth hébergée, priorité DX et zéro ops ; accepte la dépendance externe |
| **Better Auth** | MIT, bibliothèque TypeScript | 0 € (pas de facturation par utilisateur) | Moyenne ; runtime Node/TS supplémentaire | **Non embarquable dans Spring Boot** | Votre base | Backend TypeScript/Node ; imposerait un service auth séparé ici |
| **Authentik / Zitadel** | OSS self-hosted | 0 € | Moyenne/élevée | OIDC | VM OCI | IAM produit complet ; évaluer maturité et coût ops |

**Recommandation** : conserver le JWT applicatif simple en Phase 1 (YAGNI) et garder une frontière claire (`User`, rôles, claims) pour migrer vers OIDC si le besoin devient réel.

- **Keycloak** est le meilleur candidat self-hosted (SSO/MFA/LDAP) mais surdimensionné aujourd'hui : ~1,25–2 Go de RAM + PostgreSQL sur une VM 2 OCPU / 12 Go, au détriment de l'app et de l'observabilité.
- **Spring Authorization Server** est l'alternative Java-native plus légère si un OIDC maison devient nécessaire.
- **Clerk** est viable pour sa gratuité (50 000 MRU > cible 10 000) et son DX, mais fait sortir les données d'OCI et facture MFA/SSO : hors du socle « tout Oracle Always Free ».
- **Better Auth** est écarté tant que le backend est Java : il faudrait ajouter un service TypeScript dédié, sans bénéfice ici.

## Déclencheurs de réévaluation

- Logout global, révocation immédiate, MFA, SSO, BFF cookie HttpOnly, multi-apps, RBAC avancé.
