# ADR 0008 — Gestion des images

- **Statut** : Proposé
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

Le modèle `Image` stocke uniquement une `url`. Aucune stratégie n'existe pour upload, stockage, validation, taille, droits ou CDN.

## Décision

### Court terme (Phase 1)
- Conserver des URL externes **validées**.
- Validation: `https` obligatoire, longueur max, format URL, caractères sûrs; allowlist domaines optionnelle si produit souhaité.
- Pas de fetch serveur de l'URL à la création (évite SSRF) sauf contrôle explicite.
- Réponse DTO: pas d'exposition d'entités JPA liées inutilement.

### Cible (quand upload requis)
- Stockage objet compatible S3 : **Oracle Object Storage Always Free (20 Go)** ou MinIO sur block volume ; binaire hors PostgreSQL.
- Upload par URL pré-signée (préféré) ou multipart via API avec limites strictes.
- Métadonnées DB: clé objet, propriétaire, place, MIME, taille, état modération, dates.
- URL publique/CDN séparée de la clé de stockage.

## Exigences minimales avant upload réel

- AuthZ propriétaire/admin (ADR 0003).
- Validation MIME/taille/dimensions; nom fourni par client ignoré.
- Clé objet immuable générée serveur (`places/{placeId}/{uuid}`).
- Bucket privé par défaut; exposition contrôlée.
- Scan malware/modération si contenu public.
- Politique de suppression: DB + objet, avec gestion d'échec/retour.

## Conséquences

- C4 L2 à mettre à jour lors de l'ajout MinIO/S3/CDN.
- Contrat API à étendre (init upload, complete upload, métadonnées).
- Coûts/quotas à suivre dans l'Always Free : 20 Go Object Storage ou 200 Go block partagés ; tout dépassement est un choix payant explicite.

## Déclencheurs de réévaluation

- Upload utilisateur, modération d'images, CDN, ou volume média significatif.
