# LocalAdvisor

---

LocalAdvisor permet de découvrir, partager et évaluer des lieux (restaurants, cafés, salles de sport, coiffeurs…).

## Technologie principale

- 🖥 **Backend:** Spring Boot 4.1.4 (Java 25, Maven), Sécurité JWT, JPA/Hibernate (PostgreSQL)
- 🎨 **Frontend:** Vue 3, Vite, TypeScript, Pinia
- 🐘 **Base de données:** PostgreSQL

> Spring Boot 4.1.x est la ligne OSS supportée, exécutée sur Java 25 LTS ; détails dans [`docs/design/architecture.md` §6](docs/design/architecture.md#s6).

## Architecture & Conteneurisation

- Dockerfiles et `.dockerignore` sont rassemblés dans le dossier `/docker`.
- Orchestration locale via Docker Compose.
- Cible d'hébergement : **Oracle Cloud Always Free (0 €)** — A1 2 OCPU / 12 Go + 2 VM AMD micro. Tout dépassement doit être explicitement payant.
- Les variables d'environnement sont regroupées dans `stack_my_settings` (modèle CI-safe : `stack_my_settings.example`).

---

## Démarrage rapide

1. **Copier `stack_my_settings.example` vers `stack_my_settings`** et renseigner les valeurs réelles pour `DB_PASSWORD` et `JWT_SECRET`.
2. **Lancer le projet en local :**
   - Stack complète (images de production) :
     ```bash
     docker compose --env-file stack_my_settings up --build
     ```
   - Développement avec hot reload frontend/backend :
     ```bash
     docker compose --env-file stack_my_settings -f docker-compose.yml -f docker-compose.dev.yml up --build
     ```
3. **Interfaces :**
   - Frontend (SPA) : http://localhost:4173
   - Backend (API REST) : http://localhost:8080

### Développement avec hot reload

`docker-compose.dev.yml` surcharge uniquement `backend` et `frontend` par-dessus
`docker-compose.yml` (PostgreSQL et configuration commune restent partagés). Les images `dev`
sont des stages des Dockerfiles existants, construits à la demande via `--build`.

- **Frontend** : Vite sert le code monté depuis `./frontend` sur le port 4173, comme la stack
  complète. Le proxy `/api` cible `http://backend:8080` dans le réseau Compose ; hors conteneur,
  le défaut reste `http://localhost:8080`. `frontend_node_modules` est un volume nommé pour ne pas
  masquer les dépendances avec le montage du code.
- **Backend** : `dev-container.sh` surveille `src/main` et `pom.xml`, recompile avec Maven, et
  Spring Boot DevTools redémarre le contexte applicatif. `backend_target` et `maven_repo` sont des
  volumes nommés pour conserver les classes et le cache Maven entre les recréations.
- Après une modification de `package-lock.json` :
  ```bash
  docker compose --env-file stack_my_settings -f docker-compose.yml -f docker-compose.dev.yml run --rm --no-deps frontend npm ci
  docker compose --env-file stack_my_settings -f docker-compose.yml -f docker-compose.dev.yml restart frontend
  ```

### Données de test (profil `dev`)

Ajouter `SPRING_PROFILES_ACTIVE=dev` dans `stack_my_settings` (ou l'exporter avant `docker compose`) puis démarrer la stack. Le seeder (`DevDataSeeder`, idempotent) crée :
- comptes : `admin@test.local` (ADMIN), `alice@test.local`, `bob@test.local`, `chloe@test.local` — mot de passe `Password123!` ;
- 5 catégories, 25 lieux, 27 avis, 25 images et des favoris.

Le seeder est désactivé par défaut (`app.seed.enabled=false`) et n'est actif qu'avec le profil `dev`.

---

## Versions et releases

Les versions sont alignées entre `backend/localadvisor/pom.xml`, `frontend/package.json` et
`frontend/package-lock.json`. Le bump se fait sur une branche de release et passe par une MR ;
`release` tague ensuite le commit mergé sur `master`.

```bash
./scripts/release.sh bump              # crée release/vX.Y.Z, commit le bump (patch par défaut)
./scripts/release.sh bump minor --push # idem + pousse la branche pour ouvrir la MR
./scripts/release.sh check             # vérifie l'alignement des versions
git switch master && git pull --ff-only
./scripts/release.sh release --push    # tague le commit mergé + pousse (pipeline de release)
```

`bump` refuse de committer directement sur `master`/`main` : depuis `master`, il crée
automatiquement `release/vX.Y.Z`, à merger via MR avant de lancer `release`. `release` et `deploy`
(hors `--check`) doivent être lancés depuis `master`/`main` ; `release` vérifie que `master` local
est à jour avec `origin/master` avant de créer le tag annoté `vX.Y.Z` (donc sur le commit mergé) et
pousse commit + tag atomiquement. Pour retrouver le commit d'une version :
`git rev-parse vX.Y.Z^{commit}` ; les images portent les labels OCI
`org.opencontainers.image.version` et `org.opencontainers.image.revision`. Les tags `v*` sont
protégés sur GitLab et GitHub.

Le tag `vX.Y.Z` déclenche tests, build, scan de sécurité, puis le push des images avec le tag
`vX.Y.Z` uniquement si les scans passent. La production doit référencer un tag ou un digest
immuable, jamais `latest`.

---

## Déploiement (preprod / prod)

Cible : Oracle Cloud Always Free (A1 2 OCPU / 12 Go). Preprod et prod peuvent cohabiter sur la
même VM avec deux projets Compose séparés (ports, volumes et bases distincts) ; la preprod peut
être arrêtée hors usage.

- Même `docker-compose.yml` que le développement : en déploiement, les images sont tirées du
  registry et jamais reconstruites (`--no-build`).
- Configuration non secrète : `deploy/preprod.conf`, `deploy/prod.conf` (`IMAGE_TAG`, ports, base, registry).
- Secrets : `deploy/<env>.env`, non versionnés, à créer depuis `deploy/<env>.env.example`.
- Prérequis : images `vX.Y.Z` poussées par le pipeline, Docker + Compose sur la VM, `REGISTRY_USER` /
  `REGISTRY_TOKEN` renseignés si le registry GitLab est privé.
- Le script remplit `IMAGE_TAG` dans `deploy/<env>.conf` à partir de la version courante (ou du tag
  passé en argument), puis déploie. Pour promouvoir : déployer le même tag en preprod puis en prod.
- Preprod et prod utilisent des ports locaux distincts (`POSTGRES_PORT`, `BACKEND_PORT`,
  `FRONTEND_PORT`) pour cohabiter sur la même VM.

```bash
./scripts/release.sh deploy preprod --check     # valide la config sans modifier ni déployer
./scripts/release.sh deploy preprod             # remplit IMAGE_TAG, pull + up preprod
./scripts/release.sh deploy prod v1.2.3         # déploie un tag précis en prod
```

---

## Fonctionnalités principales

- Inscription/connexion avec JWT
- Ajout et recommandation de lieux
- Recherche multicritères et favoris
- Système de notation/commentaires

> Carte interactive, notifications et modération sont hors périmètre (voir `docs/design/cadrage.md` §4).

---

## API REST

Toutes les routes sont versionnées sous `/api/v1`. Les lectures publiques (`places`, `categories`, `reviews`, `images`)
sont accessibles sans jeton ; les écritures et les routes `users` exigent `Authorization: Bearer <token>`.

| Méthode | Route | Description |
|---------|-------|-------------|
| POST | `/api/v1/auth/register` | Inscription (renvoie un JWT) |
| POST | `/api/v1/auth/login` | Connexion (renvoie un JWT) |
| GET / POST | `/api/v1/categories` | Lister / créer |
| GET / PUT / DELETE | `/api/v1/categories/{id}` | Lire / modifier / supprimer |
| GET | `/api/v1/categories/{id}/places` | Lieux d'une catégorie |
| GET / POST | `/api/v1/places` | Lister / créer |
| GET / PUT / DELETE | `/api/v1/places/{id}` | Lire / modifier / supprimer |
| GET / POST | `/api/v1/reviews` | Lister (`?placeId=` ou `?userId=`) / créer |
| GET / PUT / DELETE | `/api/v1/reviews/{id}` | Lire / modifier / supprimer |
| GET / POST | `/api/v1/images` | Lister (`?placeId=` ou `?userId=`) / créer |
| GET / DELETE | `/api/v1/images/{id}` | Lire / supprimer |
| GET | `/api/v1/users` | Lister les utilisateurs (actuel ; cible ADMIN/paginé) |
| GET | `/api/v1/users/me` | Utilisateur connecté |
| GET / PUT / DELETE | `/api/v1/users/{id}` | Lire / modifier / supprimer |
| GET / POST | `/api/v1/users/{userId}/favorites` | Lister / ajouter un favori (`{ "placeId": 1 }`) |
| DELETE | `/api/v1/users/{userId}/favorites/{placeId}` | Retirer un favori |

Les erreurs respectent une enveloppe unique :

```json
{ "error": { "status": 404, "code": "not_found", "message": "...", "path": "...", "retryable": false } }
```

---
