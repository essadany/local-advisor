# Architecture cible — LocalAdvisor

> Document de référence pour l'architecture, les outils et la dette technique.
> Statut : proposition à valider. Dernière mise à jour : 2026-11-29.
> Sources : code du dépôt, `AGENTS.md`, `docs/design/cadrage.md`, ADR 0001-0010,
> [Backend from first principles](https://essadany.github.io/dev-notes-wiki/backend-from-first-principles/)
> et [Sujets classiques d'une app web pro](https://essadany.github.io/dev-notes-wiki/global-subjects/global-subjects/).

---

## 1. Résumé exécutif

LocalAdvisor est un **monolithe modulaire** Spring Boot + Vue 3 + PostgreSQL. Le cadrage fixe les volumes cibles ; le chemin de croissance est en [§4.6](#s46). Pas de cache, queue ni microservices avant besoin mesuré. Priorités :

1. **Sécurité et autorisation** (IDOR/BOLA, rôles, propriété des ressources).
2. **Contrat API propre** (DTO, validation, pagination, erreurs, OpenAPI).
3. **Intégrité des données** (migrations versionnées, contraintes, index).
4. **Exploitation** (health checks, logs, sauvegardes, CI/CD, rollback).
5. **Qualité frontend** (état serveur, guards réels, gestion d'erreurs, tests).

Spring Boot 3.4.3 n'est plus supporté OSS. Migrer vers **4.1.x** (4.1.3, support jusqu'au 31 juillet 2027) ; 4.2.0 est trop récent comme cible par défaut.

---

## 2. Contraintes et hypothèses

Les volumes, NFR, budget et périmètre sont définis dans [`cadrage.md`](cadrage.md). Ils imposent une instance simple, un déploiement HTTPS et une croissance sans réécriture ; les détails de capacité sont en [§4.6](#s46).

---

## 3. Décisions structurantes

| Décision | Résout | Aggrave | Changer si |
|---|---|---|---|
| **Monolithe modulaire** par domaine | Déploiement simple, transactions ACID, coût cognitif faible | Frontières à maintenir par discipline | Une équipe par domaine a besoin de déployer indépendamment |
| **Spring Boot 4.1.x** (pas 3.4, pas 4.2) | Versions supportées, correctifs sécurité, Java 21/25 | Migration Framework 7 / Jakarta EE 11 / Jackson 3 | 4.2 devient stable après 2-3 patchs, ou contrainte fournisseur |
| **PostgreSQL + Flyway** | Intégrité, schéma versionné, requêtes relationnelles | Migrations à écrire et tester | Volume/écriture dépassent une instance, ou besoin NoSQL réel |
| **DTO + OpenAPI** aux frontières | Contrat stable, pas d'entités JPA exposées | Mapping supplémentaire | Jamais ; c'est la base d'un API maintenable |
| **JWT en localStorage (Phase 1)** | Simplicité SPA + API | XSS peut voler le token | Passage en prod publique large → cookie HttpOnly/BFF ou OIDC/Keycloak si SSO/MFA |
| **VM Oracle Always Free + Docker Compose** | Objectif 0 €, contrôle total, reproductible | Maintenance serveur, enveloppe 2 OCPU / 12 Go à respecter | Trafic dépasse l'enveloppe gratuite → décision payante explicite |
| **Pas de cache/file/search maintenant** | Moins de pièces mobiles | Rien à ce volume | p99 DB > cible, ou recherche full-text riche |

---

## 4. Stack cible : outils et technologies

> Toutes les briques ci-dessous sont **gratuites et open source** (ou avec un free tier suffisant
> pour un projet personnel). Les quotas des services managés changent : à vérifier au moment de
> l'inscription (décembre 2026).

### 4.1 Backend

| Besoin | Choix recommandé | Pourquoi | Alternative |
|---|---|---|---|
| Runtime | **Java 21 LTS** (Phase 0) → **Java 25 LTS** (Phase 0b) | Boot 4 supporte Java 17–27 ; migrer Boot d'abord, puis Java | Java 27 (non-LTS, exclu) |
| Framework | **Spring Boot 4.1.x** | Support OSS jusqu'au 31/07/2027 | 4.2.x après stabilisation |
| Build | **Maven Wrapper** (`./mvnw`) | Reproductible, déjà en place | Gradle |
| Web | Spring Web MVC | Suffisant, mature | WebFlux (inutile ici) |
| Sécurité | Spring Security | Standard, JWT + rôles | — |
| JWT | **jjwt 0.12.7** (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | API moderne, maintenue | Nimbus JOSE+JWT |
| IAM/AuthZ externe | **Non en Phase 1** (garder JWT applicatif) | Simple, faible ops | Keycloak/Spring Authorization Server si SSO/MFA/multi-apps |
| Persistance | Spring Data JPA + Hibernate | Productif, migrations Flyway | jOOQ (si SQL complexe) |
| Migrations | **Flyway** (`flyway-core`, `flyway-database-postgresql`) | SQL-first, OSS Apache-2.0, intégré Boot/CI, sans serveur (0 €) | Liquibase (rollback natif/multi-DB) |
| Validation | Bean Validation (`jakarta.validation`) | Standard, intégré | — |
| Mapping DTO | Manuel ou **MapStruct** | Petit projet : manuel suffit | MapStruct si beaucoup de mappings |
| Documentation API | **springdoc-openapi 3.x** (3.1.1/3.2.0 pour Boot 4.1, 3.2.1 pour Boot 4.2) | Compatible Boot 4, Swagger UI | — |
| Observabilité | **Spring Boot Actuator + Micrometer** | Health probes, métriques, gratuit | — |
| Logs | SLF4J + Logback + **logstash-logback-encoder** (JSON en prod) | Logs structurés, requestId | Log4j2 |
| Tests | JUnit 5, Mockito, AssertJ | Standard | — |
| Tests d'intégration | **Testcontainers PostgreSQL** | Même DB qu'en prod, pas de H2 | — |
| Tests d'architecture | **ArchUnit** | Vérifie les règles de dépendance | Spring Modulith |
| Rate limiting | **Bucket4j** (in-process) ou nginx `limit_req` | Gratuit, suffisant en instance unique | Redis + Bucket4j distribué (plus tard) |

**À retirer / remplacer dans le `pom.xml` actuel :**

| Actuel | Problème | Cible |
|---|---|---|
| `spring-boot-starter-parent 3.4.3` | EOL OSS depuis 31/12/2025 | 4.1.x |
| `jjwt 0.9.1` + `jaxb-api 2.3.1` | API obsolète (2018), dépendance legacy | jjwt 0.12.7 (3 artefacts) |
| `springdoc 2.8.5` | Ligne 2.x pour Boot 3 | springdoc 3.x |
| `lombok 1.18.30` | Java 25 exige ≥ 1.18.40 | 1.18.40+ (1.18.48 actuel) ; `annotationProcessorPaths` déjà présent |
| `spring-dotenv` | Charge `.env` en prod | Dev uniquement ou supprimé |
| `jakarta.validation-api` version explicite | Géré par Boot | Retirer la version |
| `JShellConsole` dans `src/main` | Outil de dev packagé en prod | `src/test` ou outil séparé |
| `spring-boot-starter-web` | Boot 4 modularise les starters | Vérifier `spring-boot-starter-webmvc` |

**Java 25 (Phase 0b)** : Lombok ≥ 1.18.40 (1.18.48 actuel), Mockito ≥ 5.18, JaCoCo ≥ 0.8.14,
images Docker `maven:*-eclipse-temurin-25` / `eclipse-temurin:25-jre`. Ne pas combiner avec la
migration Boot : un seul changement de variable à la fois.

### 4.2 Frontend

| Besoin | Choix recommandé | Pourquoi | Alternative |
|---|---|---|---|
| Framework | **Vue 3.5.x** stable + `<script setup lang="ts">` | 3.6 encore en RC (déc. 2026) ; 3.5 maintenu | Vue 3.6 dès sa sortie stable |
| Build | **Vite 8.x** | Vite 6.2.2 non supporté (seul 6.4 reçoit les correctifs) | Vite 7.3 si un plugin bloque |
| Langage | TypeScript strict, pas de `any` ; TS 6.0.x + vue-tsc 3 | Max supporté par `typescript-eslint` 8.75 (<6.1) ; TS 7 bloqué par l'outillage | TS 7 dès support lint |
| État UI | **Pinia 4** (setup stores) | Requiert Vue ≥ 3.5.11 et TS ≥ 5.6 | Pinia 3 tant que Vite 6 est conservé |
| État serveur | **TanStack Query pour Vue** | Cache, pagination, invalidation, retries | Pinia bien structuré (sans cache maison) |
| Routing | **Vue Router 5** + guards basés sur l'état réel | Requiert Vite ≥ 7.3 et Vue ≥ 3.5.34 | Vue Router 4 tant que Vite 6 est conservé |
| HTTP | **openapi-typescript + openapi-fetch** | Types générés depuis OpenAPI, client unique | Wrapper `fetch` maison |
| Formulaires | **vee-validate + zod** | Validation partagée, messages clairs | zod seul |
| UI | Tailwind CSS 4 | Déjà en place | — |
| Tests unitaires | **Vitest 5** + Vue Test Utils | Aligné Vite 8 ; Node ≥ 22.12 | — |
| Mock API | **MSW** | Tests réalistes sans backend | mocks manuels |
| E2E | **Playwright** | Parcours critiques, gratuit | Cypress (actuel ; migration = lot dédié) |
| Lint/format | ESLint flat config + Prettier | Déjà en place | — |
| Runtime Node (Docker) | **Node 24 LTS** | Node 20 EOL depuis avril 2026 ; image `node:24-alpine` | Node 22 LTS |

**Ordre de migration frontend** (un seul lot dédié) : Node 24 → Vite 8 + `@vitejs/plugin-vue` 6 +
Vitest 5 + vue-tsc 3 → Pinia 4 + Vue Router 5 → TypeScript 7. Ne pas monter Vue 3.6 (RC) en
production ; `vue-router 5` exige Vite ≥ 7.3 et Vue ≥ 3.5.34.

### 4.3 Données

| Besoin | Choix | Note |
|---|---|---|
| Base principale | PostgreSQL 16 (actuel) | EOL 2028 ; envisager 17/18 ensuite |
| Migrations | Flyway | Baseline + migrations incrémentales ; SQL-first, Apache-2.0, sans serveur |
| Recherche | **PostgreSQL full-text** (`tsvector` + GIN) | Suffisant pour ~10 000 lieux ; pas d'Elasticsearch |
| Cache | Aucun au démarrage | Si besoin : Caffeine in-process ou cache HTTP |
| Files/jobs | Aucun au démarrage | Si besoin : `@Async`/`@Scheduled` ou table de jobs |
| Objets (images) | **Oracle Object Storage Always Free (20 Go)** ou MinIO sur block volume | URL pré-signées, binaire hors DB ; R2 seulement si sortie d'OCI acceptée |
| Sauvegardes | `pg_dump -Fc` + rclone vers Object Storage (20 Go) ou block volume | Tester la restauration ; rétention dans les 20 Go |
| Import lieux | API publique (OSM/Overpass, GeoNames) ou CSV | Idempotent, streamé, validé |

**Import initial des lieux (10 000)** : chargement via une API publique (OpenStreetMap/Overpass,
GeoNames) ou un fichier CSV fourni. L'import doit être **idempotent** (clé naturelle
`source + external_id`), **streamé** (pas de chargement complet en mémoire) et **validé**
(coordonnées, catégorie, doublons). Les lieux ajoutés par les utilisateurs suivent le même modèle
avec `source = USER` (ou `OSM`/`GEONAMES`/`CSV`). Index unique sur `(source, external_id)` et recherche full-text pour éviter
les doublons.

<a id="s44" name="s44"></a>

### 4.4 Infra, CI/CD et exploitation

| Besoin | Choix gratuit / recommandé | Note |
|---|---|---|
| Conteneurs | Docker + Docker Compose | Déjà en place |
| Reverse proxy / TLS | **Caddy** (TLS auto) ou nginx + Certbot | Caddy simplifie HTTPS |
| DNS / CDN | **Cloudflare** free | DNS, proxy, TLS, cache statique |
| CI/CD | **GitLab CI/CD** | Free tier GitLab.com ou runner **léger** self-hosted sur VM AMD micro (pas sur l'A1 en prod) |
| Registry images | **GitLab Container Registry** | Intégré au projet GitLab |
| Hébergement | **Oracle Cloud Always Free** : A1 **2 OCPU / 12 Go** + 2 AMD micro | 200 Go block, 20 Go objet, 10 To egress, LB 10 Mbps |
| PaaS (démo) | Fly.io / Render / Koyeb | Cold starts, quotas serrés, « not for production » — **hors objectif 0 €** |
| PostgreSQL managé | **Aucun** : Autonomous DB est Oracle DB, pas PostgreSQL | Postgres auto-hébergé sur la VM ; Neon/Supabase seulement en dev, hors objectif |
| Métriques | **Prometheus** + Micrometer/Actuator | Scrape `/actuator/prometheus`, OSS reconnu entreprise |
| Dashboards | **Grafana** | Visualisation, alerting visuel |
| Logs | **Loki** + Promtail/Alloy (optionnel) | Agrégation logs ; commencer simple si volume faible |
| Alerting | **Alertmanager** (+ Uptime Kuma optionnel) | Alertes SLO/symptômes, routage |
| Traces | **OpenTelemetry** (optionnel, Phase 2+) | Ajouter quand multi-services/debug latence |
| Secrets | Variables GitLab CI/CD masked/protected + `.env` serveur `chmod 600` | SOPS + age en option |
| Scan sécurité | Trivy + Gitleaks/TruffleHog | CI bloquante |

#### Fournisseurs gratuits : priorité à la capacité durable

| Fournisseur | Verdict |
|---|---|
| **Oracle Cloud Always Free** | **Cible unique 0 €** : A1 2 OCPU / 12 Go (1 500 OCPU-h + 9 000 Go-h/mois), 2 AMD micro, 200 Go block, 20 Go objet, 10 To egress, LB 10 Mbps. Région home unique, pas de SLA, récupération si inactif 7 j. |
| Autres (Google, AWS, Fly, Render, Neon, Hetzner/OVH) | **Hors objectif** : régions/quotas limités, crédits, cold starts ou coût non nul. Réservés à une démo ou à une décision payante explicite. |

> Oracle a réduit l'allocation A1 de 4 OCPU / 24 Go à **2 OCPU / 12 Go** en juin 2026 : ne pas
> dimensionner sur l'ancienne valeur. Les 20 Go d'Object Storage valent pour un compte
> **Always Free-only**. Détail des quotas et répartition : [§4.6](#s46).

### 4.5 Ce qu'on n'ajoute pas maintenant (YAGNI)

Ces briques ne sont **pas nécessaires au volume actuel**, mais l'architecture est conçue pour les
accueillir sans réécriture (voir [§4.6](#s46)).

- **Redis** : pas de session serveur, pas de cache nécessaire à 6 req/s.
- **Kafka/RabbitMQ** : pas d'asynchronisme métier critique.
- **Elasticsearch/Meilisearch** : Postgres full-text suffit.
- **Kubernetes** : un Compose sur la VM gratuite est plus simple et moins cher.
- **Microservices** : le monolithe modulaire scale les équipes, pas les machines.
- **CDN pour l'API** : seuls les assets statiques et images en bénéficient.

<a id="s46" name="s46"></a>

### 4.6 Capacité, croissance et chemin de scalabilité

Préparer la croissance sans construire prématurément : éviter les choix qui bloquent le scale-out.

**Principes qui rendent la croissance possible dès aujourd'hui :**

- API **stateless** (JWT, pas de session serveur) → plusieurs instances derrière un load balancer.
- **Pagination** partout, jamais `findAll` exposé → coût mémoire constant.
- **Index** sur toutes les FK et colonnes de filtre/tri → dégradation linéaire, pas quadratique.
- **Assets et images hors de l'app** (nginx/CDN/Object Storage) → l'API ne sert que du JSON.
- **Migrations versionnées** → changement de schéma sûr en production.
- **Requêtes ciblées** (pas de N+1) → la latence ne suit pas le volume.

**Enveloppe Always Free à ne pas dépasser (décembre 2026) :**

| Ressource | Quota gratuit | Répartition cible |
|---|---|---|
| CPU / RAM A1 | 2 OCPU / 12 Go | 1 VM : Spring ~1-2 Go, PostgreSQL ~2-3 Go, OS/Caddy ~1 Go |
| VM AMD micro | 2 × (1/8 OCPU, 1 Go) | Observabilité légère / runner CI, pas la prod |
| Block storage | 200 Go (boot inclus) | OS 50 Go + data/sauvegardes locaux ~150 Go |
| Object storage | 20 Go (compte Always Free-only) | Sauvegardes `pg_dump` (+ images futures) |
| Réseau | 10 To egress/mois, LB 10 Mbps | plafonne un éventuel multi-instance |
| Région | home region unique | pas de multi-région gratuit |

**Chemin de croissance par palier (déclencheurs mesurés, pas anticipés) :**

| Palier | Volume indicatif | Ce qui tient | Ce qu'on ajoute | Déclencheur |
|---|---|---|---|---|
| 0 (cible actuelle) | ~10k users, ≤20k lieux | 1 VM A1 2 OCPU / 12 Go + Postgres | — | — |
| 1 | ~30–50k users, 50–100 req/s | **Plafond Always Free, à valider par mesure** | Index, cache HTTP, tuning pool, full-text | p95 API > 300 ms malgré optimisation |
| 2 | ~200k users, 500 req/s | **Hors Always Free** | Scale-out payant : réplicas, LB à plus de 10 Mbps, cache managé | Décision budgétaire explicite |
| 3+ | >200k, multi-région | **Hors objectif** | Sharding, multi-région, Redis/CDN API | Une seule DB/VM ne suffit plus |

La cible **10k users / 20k lieux** laisse une marge confortable sur 2 OCPU / 12 Go. Le palier
~50k users / 100 req/s est un **plafond à mesurer**, pas une garantie : le LB gratuit (10 Mbps)
et Postgres sur la même VM bornent le débit soutenu.

**Règle** : on ne passe au palier suivant que lorsqu'un **chiffre** l'exige (p95, CPU, lag de
réplica) **et** qu'une décision budgétaire explicite autorise de sortir de l'Always Free. Ajouter
du cache ou une queue sans mesure ajoute de la complexité et des bugs. Le LB gratuit à 10 Mbps
borne de toute façon le débit soutenu d'un montage multi-instance.

**Ce qui casserait la scalabilité (à éviter) :**

- État en mémoire par instance (compteurs, cache maison non partagé) → bloque le multi-instance.
- `findAll`/collections lazy sérialisées → charge mémoire qui explose avec le volume.
- Sessions serveur ou sticky sessions → empêche le load balancing simple.
- Uploads binaires en DB ou sur disque local de l'instance → ne scale pas et complique le rollback.
- Requêtes N+1 → latence proportionnelle au nombre d'items.

---

## 5. Architecture applicative cible

### 5.1 Principe : monolithe modulaire, pas microservices

```
┌─────────────────────────────────────────────────────────────┐
│                     SPA Vue 3 (nginx)                       │
│  features/auth  features/places  features/reviews  ...      │
└───────────────────────────┬─────────────────────────────────┘
                            │ HTTPS /api
┌───────────────────────────▼─────────────────────────────────┐
│                  API Spring Boot (monolithe)                 │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐           │
│  │  auth   │ │  place  │ │ review  │ │favorite │  modules  │
│  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘           │
│       └───────────┴───────────┴───────────┘                │
│                     shared (security, error, web)           │
└───────────────────────────┬─────────────────────────────────┘
                            │ JDBC
┌───────────────────────────▼─────────────────────────────────┐
│                    PostgreSQL 16                            │
│         migrations Flyway · contraintes · index             │
└─────────────────────────────────────────────────────────────┘
```

Règles :

- Un module possède **ses données** et son API applicative.
- Un module ne lit pas directement les tables d'un autre module.
- Les échanges internes passent par des services ou des événements internes.
- Pas de réseau entre modules : ce sont des packages, pas des services.

### 5.2 Organisation backend recommandée

Approche pragmatique : **couches classiques par fonctionnalité**, pas d'hexagonal complet sur un
CRUD simple. L'hexagonal/DDD complet est justifié quand le domaine est riche ; ici, il ajouterait
des interfaces passe-plat.

```
com.essadany.localadvisor
├── LocalAdvisorApplication.java
├── shared/
│   ├── config/          # SecurityConfig, OpenApiConfig, WebConfig
│   ├── error/           # ApiError, GlobalExceptionHandler, exceptions
│   ├── security/        # JwtService, JwtAuthenticationFilter, CurrentUser
│   └── web/             # RequestIdFilter, PageResponse, pagination
├── auth/
│   ├── api/             # AuthController, LoginRequest, RegisterRequest, AuthResponse
│   ├── application/     # AuthService (register, login)
│   └── infrastructure/  # TokenIssuer, UserDetailsAdapter
├── user/
│   ├── api/             # UserController, UserResponse, UpdateUserRequest
│   ├── application/     # UserService
│   ├── domain/          # User, Role
│   └── infrastructure/  # UserRepository (Spring Data)
├── category/
│   ├── api/ application/ domain/ infrastructure/
├── place/
│   ├── api/ application/ domain/ infrastructure/
├── review/
│   ├── api/ application/ domain/ infrastructure/
├── favorite/
│   ├── api/ application/ domain/ infrastructure/
└── image/
    ├── api/ application/ domain/ infrastructure/
```

**Règle de dépendance :**

```
api ──▶ application ──▶ domain
              │
              ▼
        infrastructure (JPA, stockage, clients externes)
```

- `api` ne dépend jamais de `infrastructure`.
- `domain` ne dépend ni de `api` ni de `infrastructure`.
- Les contrôleurs ne retournent jamais une entité JPA.
- Les repositories ne sont jamais injectés dans les contrôleurs.

**Nuance importante** : garder les entités JPA dans `domain` est acceptable pour ce projet. Si le
domaine devient riche (règles de notation, modération, etc.), séparer `Place` (domaine) de
`PlaceEntity` (JPA) et introduire des ports. Ne pas le faire maintenant : ce serait de la
sur-ingénierie.

**Vérification automatique** : ArchUnit encode ces règles (pas de dépendance `api → infrastructure`,
`domain` isolé) et casse le build en cas d'écart.

### 5.3 Organisation frontend recommandée

```
frontend/src/
├── app/                 # main.ts, App.vue, router, providers
├── shared/
│   ├── api/             # client openapi-fetch, gestion 401/erreurs
│   ├── components/      # boutons, inputs, layout
│   ├── composables/     # useAuth, usePagination
│   └── utils/           # format, dates, guards
├── features/
│   ├── auth/            # api, components, composables, stores, views
│   ├── places/
│   ├── categories/
│   ├── reviews/
│   ├── favorites/
│   └── users/
└── assets/
```

Règles :

- Une feature n'importe pas les internals d'une autre feature ; passer par `shared`.
- Les vues gèrent explicitement `loading`, `empty`, `error`, `success`.
- L'état serveur (places, avis) n'est pas recopié dans Pinia si TanStack Query est utilisé.
- Pinia sert à l'état UI/session, pas de cache de données serveur.
- Les guards router s'appuient sur l'état auth réel, jamais sur un flag `isAdmin` local.

### 5.4 Flux d'une requête

```
Vue view
  → feature/api (openapi-fetch + token)
    → nginx /api
      → Spring Security (JWT → SecurityContext)
        → Controller (DTO in, validation)
          → Service (règles métier, transactions, autorisation)
            → Repository (JPA)
              → PostgreSQL
          ← DTO out (jamais l'entité)
        ← enveloppe erreur normalisée
      ← JSON
  ← état serveur (TanStack Query / store)
```

---

<a id="s6" name="s6"></a>

## 6. Migration Spring Boot : oui, il faut migrer

### 6.1 Pourquoi maintenant

| Version | Sortie | Support OSS | État (déc. 2026) |
|---|---:|---:|---|
| 3.4 | 30/11/2024 | 31/12/2025 | **EOL** — plus de correctifs sécurité gratuits |
| 3.5 | 31/05/2025 | 30/06/2026 | EOL |
| 4.0 | 30/11/2025 | 31/12/2026 | Bientôt EOL |
| 4.1 | 30/06/2026 | 31/07/2027 | **Recommandé** |
| 4.2 | 19/11/2026 | 31/12/2027 | Dernier, mais très récent |

Le projet est sur **3.4.3**, donc sur une branche **non supportée depuis près d'un an**. Ce n'est
pas seulement une question de nouveauté : les correctifs de sécurité ne sont plus publiés
gratuitement pour cette branche.

### 6.2 Cible recommandée

- **Spring Boot 4.1.3** (dernier patch 4.1.x) pour la production.
- **Spring Boot 4.2.0** est la dernière version, mais sortie le 19 novembre 2026 : attendre 2-3
  patchs avant de l'adopter, sauf si une fonctionnalité précise le justifie.
- **Java 21** pour la Phase 0 (migration Boot). Boot 4 supporte Java 17 à 27.
- **Java 25 LTS** ensuite (Phase 0b) : support jusqu'en 2033, mais Lombok ≥ 1.18.40, Mockito ≥ 5.18,
  JaCoCo ≥ 0.8.14 et images Docker Temurin 25. Ne pas viser Java 27 (non-LTS).

### 6.3 Impacts de la migration 3.4 → 4.1

| Domaine | Changement | Action |
|---|---|---|
| Spring Framework | 6 → 7 | Vérifier dépréciations, `RestTemplate` → `RestClient` |
| Jakarta EE | 10 → 11 | Mettre à jour imports/dépendances |
| Hibernate | 6 → 7 | Tester mappings, dialecte, requêtes |
| Jackson | 2 → 3 (selon stack) | Vérifier sérialisation, modules, springdoc |
| springdoc | 2.x → 3.x | Utiliser 3.1.1/3.2.0 (Boot 4.1) ou 3.2.1 (Boot 4.2), tester Swagger UI |
| jjwt | 0.9.1 → 0.12.7/0.13.0 | Réécrire `JwtUtil`, retirer `jaxb-api` |
| Lombok | 1.18.30 → 1.18.40+ | Java 25 ; `annotationProcessorPaths` déjà présent |
| Tests | Boot Test 4 | Vérifier Mockito/AssertJ/Testcontainers |
| Starters | Modularisation Boot 4 | Vérifier `spring-boot-starter-webmvc` |

### 6.4 Étapes de migration

1. Créer une branche dédiée, geler les fonctionnalités.
2. Mettre à jour le parent Boot vers 4.1.3 en restant sur Java 21, lancer `./mvnw -B verify`.
3. Corriger les erreurs de compilation (Jakarta, Hibernate, Jackson).
4. Migrer jjwt vers 0.12.7 et supprimer `jaxb-api`.
5. Migrer springdoc vers 3.x et vérifier `/v3/api-docs`.
6. Ajouter les tests manquants **avant** de refactorer (filet de sécurité).
7. Mettre à jour Docker (image JRE 21, healthcheck Actuator).
8. Valider en local avec Testcontainers, puis en staging.
9. Déployer avec rollback prêt (image précédente).

**Critère d'acceptation** : `./mvnw -B verify` vert, application démarre, login/CRUD fonctionnent,
Swagger accessible, healthcheck OK, aucune régression fonctionnelle.

### 6.5 Lots suivants (hors migration Boot)

- **Phase 0b — Java 25 LTS** : bumper Lombok, Mockito/JaCoCo si nécessaire, passer les images
  Docker en Temurin 25, puis relancer `./mvnw -B verify` et les tests d'intégration. Un commit dédié.
- **Frontend (fait, sauf TS 7)** : Node 24 → Vite 8 + plugin-vue 6 + Vitest 5 + vue-tsc 3 →
  Pinia 4 + Vue Router 5. TypeScript 6.0.x en place ; TS 7 bloqué par `typescript-eslint` (< 6.1).
  Build, type-check, tests et image Docker `node:24-alpine` vérifiés.
- **E2E Cypress → Playwright** : lot dédié, sur une branche séparée de la migration de stack.

---

## 7. Dette technique (synthèse)

> Détail, preuves et écarts : `conception/AUDIT-UML.md`, ADR 0002–0010, `securite.md`,
> `contrat-api.md`, `strategie-tests.md`.

| Priorité | Chantiers | Référence |
|---|---|---|
| **P0 — avant prod** | Boot 4.1 ; Flyway + `validate` ; profils/`show-sql=false` ; authz JWT/propriétaire ; DTO + pagination ; `/users/me/favorites` ; Actuator + healthchecks ; réseau Compose interne + TLS ; tests authz + Testcontainers ; CI bloquante | ADR 0002–0007 |
| **P1 — après prod** | Rate limiting, headers/CORS, Swagger protégé, Audit JPA/`Instant`, rating dérivé, OpenAPI en CI, observabilité minimale | ADR 0005/0006/0009 |
| **P2 — continu** | soft delete, nommage JSON, N+1 résiduels, RGPD/modération | Audit |

**Frontend** : source d'auth unique, guards `meta.public`, client API typé, TanStack Query, tests
Vitest et scripts `lint:check`/`test:unit:ci` (ADR 0010).

---

## 8. Plan par phases

| Phase | Priorités |
|---|---|
| 0 — Mise à niveau | Migrer vers Boot 4.1, retirer les dépendances obsolètes, sécuriser le build et les tests. |
| 1 — Backend | Flyway, profils, DTO/pagination, authz, Actuator et CI bloquante. |
| 2 — Frontend | Auth unique, guards, client API typé, état serveur et tests. |
| 3 — Production | HTTPS, sauvegardes restaurables, monitoring, rate limiting et runbook. |
| 4 — Produit | Upload, recherche avancée, récupération de compte et modération selon le besoin. |

Les critères et étapes détaillés figurent dans les ADR et les documents spécialisés.

---

## 9. Déploiement production dans l'enveloppe Always Free

### 9.1 Objectif 0 € — VM Oracle Always Free + Docker Compose (recommandée)

```
Internet
   │ 443 (HTTPS)
   ▼
Cloudflare (DNS, TLS, proxy, cache statique)
   │
   ▼
Caddy (TLS auto, reverse proxy)
   ├── /        → frontend:4173 (nginx static)
   └── /api     → backend:8080 (Spring Boot)
                      │
                      ▼
               PostgreSQL 16 (volume)
                      │
                      └── pg_dump → Oracle Object Storage (20 Go)
```

- **Oracle Cloud Always Free** : VM Ampere A1 **2 OCPU / 12 Go** + 2 VM AMD micro pour
  l'observabilité/CI légère. Aucun VPS payant dans l'objectif ; un repli payant (Hetzner/OVH)
  serait une décision explicite hors budget.
- Quotas à respecter : 200 Go block (boot inclus), 20 Go object storage, 10 To egress/mois,
  LB 10 Mbps, région home unique, pas de SLA.
- Seul Caddy expose 80/443 ; backend et DB restent sur le réseau interne.
- Cloudflare devant Caddy pour DNS, TLS et protection DDoS de base.
- Prometheus/Grafana/Alertmanager sur les micros AMD (ou budget RAM réservé sur l'A1) pour la
  visibilité, sans sortir de l'enveloppe.

### 9.2 Option B — PaaS + base managée (hors objectif 0 €)

- **Fly.io / Railway / Render** pour l'API et le frontend.
- **Neon / Supabase** pour PostgreSQL.
- **Cloudflare R2** pour les images.
- Avantages : moins de maintenance serveur. Inconvénients : cold starts, limites free,
  connexions DB limitées, coût qui monte vite. **Non aligné avec l'objectif Always Free** :
  réservé à une démo ou à un choix payant explicite.

### 9.3 CI/CD

GitLab CI/CD exécute les tests, builds et scans définis dans [la stratégie de tests](strategie-tests.md). Secrets masked/protected ; images taguées par SHA pour faciliter le rollback. Exécuter Flyway au démarrage ou via un job dédié, selon la politique retenue.

<a id="s94" name="s94"></a>

### 9.4 Sauvegardes, monitoring, secrets

Sauvegardes quotidiennes, rétention et objectifs RPO/RTO : voir [`cadrage.md`](cadrage.md). Probes, logs, métriques et runbook : [`observabilite-exploitation.md`](observabilite-exploitation.md). Secrets, TLS et contrôles d'accès : [`securite.md`](securite.md).

### 9.5 Checklist avant ouverture publique

Voir `securite.md` (authz, secrets, headers) et `observabilite-exploitation.md` (probes, runbook).
Minimum : HTTPS + domaine, Flyway `validate`, autorisation testée, rate limiting, sauvegardes
restaurées, healthchecks/monitoring, CI verte et rollback testé, aucun secret dans le dépôt/images.

---

## 10. Risques et point faible

**Ce qui casse en premier aujourd'hui** : l'absence d'autorisation réelle (IDOR/BOLA) et la version
Spring Boot non supportée. Un utilisateur authentifié peut modifier les données d'un autre, et
aucun correctif de sécurité n'arrive plus sur 3.4.x. Ce sont les deux chantiers P0.

**Ensuite** : une instance unique + PostgreSQL sans sauvegarde testée. Une panne disque ou une
migration ratée peut perdre les données. La sauvegarde et le rollback sont plus importants que la
scalabilité à ce volume. S'ajoute la contrainte Always Free : **2 OCPU / 12 Go**, région home
unique, pas de SLA, récupération possible si l'instance reste inactive 7 jours. Le dimensionnement
et l'observabilité doivent rester dans cette enveloppe ; sortir exigera une décision payante.

**Enfin** : l'état serveur frontend dupliqué et les guards basés sur `localStorage` donnent une
fausse impression de sécurité et des incohérences UX. TanStack Query + guards réels corrigent cela.

**Ce qui ne casse pas encore** : le volume (6 req/s) ne justifie ni cache, ni queue, ni sharding.
Ne pas les ajouter avant qu'un chiffre le impose.

---

## 11. Références

### Documents du projet

- `AGENTS.md` — règles et workflow.
- `docs/design/cadrage.md` — périmètre, NFR, hypothèses.
- `docs/design/contrat-api.md` — contrat API cible.
- `docs/design/securite.md` — menaces et matrice d'autorisation.
- `docs/design/strategie-tests.md` — pyramide et CI.
- `docs/design/observabilite-exploitation.md` — probes, logs, runbook.
- `docs/design/adr/` — décisions d'architecture (ADR 0001–0010).
- `conception/AUDIT-UML.md` — écarts code/diagrammes.

### Wiki de référence

- [Backend from first principles](https://essadany.github.io/dev-notes-wiki/backend-from-first-principles/)
- [Sujets classiques d'une app web pro](https://essadany.github.io/dev-notes-wiki/global-subjects/global-subjects/)
- [Monolithe modulaire vs microservices](https://essadany.github.io/dev-notes-wiki/global-subjects/34-monolithe-modulaire-vs-microservices/)
- [Conteneurisation, CI/CD, health checks](https://essadany.github.io/dev-notes-wiki/global-subjects/31-conteneurisation-cicd-health-checks/)

### Versions et support

- [Oracle Cloud Always Free Resources](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm) — quotas à vérifier à l'inscription (2 OCPU / 12 Go, 200 Go, 20 Go objet, 10 To egress depuis juin 2026)
- [Spring Boot support / EOL](https://endoflife.date/spring-boot)
- [Spring Boot 4.2.0 release](https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/)
- [Java SE support roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [Lombok changelog](https://projectlombok.org/changelog)
- [Vue releases](https://github.com/vuejs/core/releases)
- [Vite releases](https://vite.dev/releases)
- [Node.js releases](https://nodejs.org/en/about/previous-releases)
- [springdoc-openapi compatibility](https://github.com/springdoc/springdoc-openapi)
- [jjwt releases](https://github.com/jwtk/jjwt/releases)
