# Cadrage — LocalAdvisor

> À revoir avant toute fonctionnalité. Les valeurs **(hypothèse)** sont à confirmer et à réévaluer si elles changent.

## 1. Problème en une phrase

Plateforme collaborative pour découvrir, partager et évaluer les lieux d'une ville.

<a id="s2" name="s2"></a>

## 2. Exigences fonctionnelles (cœur)

1. **Authentification** — un visiteur peut s'inscrire et se connecter ; un utilisateur
   authentifié obtient un JWT et accède à ses actions.
2. **Catalogue de lieux** — consulter, rechercher et filtrer les lieux par catégorie,
   note et mot-clé ; consulter la fiche d'un lieu (avis, images, favoris).
3. **Avis et notes** — un utilisateur authentifié publie, modifie et supprime ses avis.
4. **Favoris** — un utilisateur authentifié ajoute et retire des lieux de ses favoris.

Notifications, carte interactive, modération et suggestion de catégorie sont hors périmètre ([§4](#s4)).

## 3. Exigences non fonctionnelles

| Axe | Cible | Statut |
|---|---|---|
| Échelle | 10 000 utilisateurs, 10 000 lieux importés (API/CSV) + ajouts utilisateurs, 5 000 avis **(hypothèse)** | À confirmer |
| Ratio lecture/écriture | 10:1 (lecture dominante) **(hypothèse)** | À confirmer |
| Latence | p99 < 500 ms sur les lectures, p99 < 800 ms sur les écritures **(hypothèse)** | À confirmer |
| Disponibilité | 99,5 % best effort, **sans SLA** (une instance, une région) **(hypothèse)** | À confirmer |
| Cohérence | Forte (PostgreSQL ACID) | Imposé par le stack |
| Durabilité | Volume Docker `dbdata` ; RPO 24 h / RTO 4 h **(hypothèse)** | À confirmer |
| Sécurité | JWT HS256, durée 2 h, mots de passe BCrypt, routes d'écriture authentifiées | Partiel (voir audit) |
| Données personnelles | Email, nom, mot de passe haché ; aucune donnée sensible | À documenter |
| Hébergement / budget | Oracle Cloud Always Free, **0 € récurrent** ; quotas détaillés dans [`architecture.md`](architecture.md) | Imposé (objectif) |

<a id="s4" name="s4"></a>

## 4. Hors périmètre (explicite)

- Notifications (e-mail / push) sur les nouveaux avis.
- Carte interactive et géolocalisation.
- Application mobile native.
- Modération et tableau de bord administrateur.
- Upload de fichiers image / stockage objet (aujourd'hui : URL uniquement).
- Suggestion de catégorie par les utilisateurs.
- Multi-région, haute disponibilité, réplication.
- Refresh token et révocation de session.
- Dépassement des quotas Always Free : scale-out payant explicite.

> Ces éléments peuvent revenir plus tard, mais **ne doivent pas apparaître comme livrés**
> dans le README ni dans les diagrammes.

## 5. Hypothèses porteuses

- Une VM Oracle Always Free, une région, sans SLA ; développement via Docker Compose. Quotas et risques : `architecture.md`.
- Aucun système externe en production à ce jour ; l'import initial de lieux (OSM/GeoNames/CSV) est une cible, sans fournisseur d'identité, de mail ou de stockage.
- Le frontend et l'API sont servis derrière nginx (`/api` → `backend:8080`).
- Le rôle `ADMIN` existe en base mais n'est pas exploité par les règles d'accès.
- La note d'un lieu (`Place.rating`) est saisie aujourd'hui, pas calculée ; cible `ratingAvg`/`ratingCount` dérivés des avis.
- Les listes ne sont pas paginées : à corriger avant la montée en volume (import de 10 000 lieux).

## 6. Chiffres clés (à passer au dimensionnement)

| Indicateur | Estimation (hypothèse) |
|---|---|
| Utilisateurs actifs | 10 000 |
| Lieux | 10 000 importés (API/CSV) + ajouts utilisateurs |
| Avis | 5 000 |
| Lectures / jour | ~50 000 (≈ 0,6 lecture/s en moyenne, ~6/s en pic) |
| Écritures / jour | ~5 000 (≈ 0,06 écriture/s en moyenne, ~1/s en pic) |
| Stockage | < 100 Mo de données métier / an |
| Hébergement | Oracle Always Free (détails dans [`architecture.md`](architecture.md)) |
| Stockage / réseau | Sous l'enveloppe gratuite ; détails dans [`architecture.md`](architecture.md) |

**Conclusion :** un monolithe Spring Boot + PostgreSQL suffit aux volumes cibles ; ni cache, ni file de messages, ni sharding ne sont justifiés. Les 10 000 utilisateurs et 20 000 lieux tiennent avec marge dans l'enveloppe Always Free (2 OCPU / 12 Go) ; le plafond pratique (~50k users) reste à mesurer. Chemin de croissance : [`architecture.md` §4.6](architecture.md#s46).

## 7. Validation

- [x] Au moins un élément est hors périmètre ([§4](#s4)).
- [x] Chaque exigence non fonctionnelle a un nombre ou une mention « n/a ».
- [x] Les hypothèses sont écrites et identifiées comme telles.
- [x] Le cœur fonctionnel est limité à 4 fonctions ([§2](#s2)).

---

### Références

- Architecture, stack et dette technique : `architecture.md`
- C4 niveau 1 : `c4-niveau1-contexte.html`
- C4 niveau 2 : `c4-niveau2-conteneurs.html`
- Audit UML : `../../Conception/UML/AUDIT-UML.md`
