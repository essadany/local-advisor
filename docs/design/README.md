# Conception — LocalAdvisor

Références de conception à maintenir avec le code : toute divergence se corrige dans le même PR.

## Ordre de lecture

1. `cadrage.md` — exigences, NFR et périmètre.
2. `architecture.md` — stack cible, migration Spring Boot et déploiement.
3. `c4-niveau1-contexte.html` — système, acteurs, dépendances.
4. `c4-niveau2-conteneurs.html` — SPA, API, DB, observabilité/probes cibles.
5. `c4-niveau3-composants-backend.html` — composants internes API (web, sécurité, domaine, persistance, transverse).
6. `sequences/` — séquences **cibles** (auth, écritures protégées/IDOR ; sources PlantUML). L'état **réel** correspondant vit dans `conception/`.
7. `adr/` — décisions structurantes (ADR 0001–0010).
8. `contrat-api.md` — DTO, autorisation, pagination et erreurs.
9. `securite.md` — menaces et checklist PR.
10. `strategie-tests.md` — tests et CI.
11. `observabilite-exploitation.md` — probes, logs, métriques et runbook.
12. `../../conception/AUDIT-UML.md` — écarts diagrammes/code.
13. `../../conception/*.puml` — sources UML **réelles** (état implémenté).

## UML : réel vs cible

Deux ensembles volontairement séparés, jamais fusionnés :

- `conception/*.puml` — **réel** (as-built), titres `Scénario réel`. Reflète le code actuel.
- `docs/design/sequences/*.puml` — **cible** (target), titres `Cible —`. Reflète les ADR.

Quand une séquence existe dans les deux, la version cible remplace la version réelle une fois
implémentée : on met à jour `conception/` puis on retire la cible si elle n'apporte plus rien.
Exemple de paire : `conception/sequence-connexion.puml` (réel) ↔ `sequences/auth-login-register.puml` (cible).

## État des décisions

| ADR | Statut | Note |
|---|---|---|
| 0001 Architecture monolithique modulaire | Accepté | Cible stable à petite échelle |
| 0002 Auth JWT stateless | Accepté (réserves) | Rotation/révocation à cadrer |
| 0003 Autorisation & propriété | Proposé, bloquant Phase 1 | IDOR/BOLA à fermer avant features |
| 0004 PostgreSQL & migrations | Proposé, bloquant Phase 1 | Flyway + contraintes/index |
| 0005 Contrat API & DTO | Proposé, bloquant Phase 1 | DTO, pagination, OpenAPI |
| 0006 Observabilité & exploitation | Proposé, bloquant Phase 1 | Actuator + probes + logs |
| 0007 Stratégie tests & CI | Proposé, bloquant Phase 1 | CI bloquante + Testcontainers |
| 0008 Gestion images | Proposé | URL validées court terme |
| 0009 Config/secrets/profils | Proposé, bloquant Phase 1 | profils + fail-fast |
| 0010 Frontend architecture/qualité | Proposé | refactor progressif |

## Mise à jour

- Fonctionnalité : cadrage ; décision structurante : ADR.
- API : contrat + OpenAPI ; conteneurs : C4 niveau 2.
- Modèle : UML classes + migration Flyway.
- Toujours versionner la source texte des diagrammes.
