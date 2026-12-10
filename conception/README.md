# Diagrammes UML — LocalAdvisor

Les diagrammes sont écrits en **PlantUML** (`.puml`), donc versionnables et modifiables en revue. Les anciens exports PNG (11/03/2025) ont été supprimés : les sources `.puml` sont la référence.

## Fichiers

| Fichier | Type | Scénario |
|---|---|---|
| `cas-utilisation.puml` | Cas d'utilisation | Acteurs et fonctions, avec éléments non implémentés en pointillés |
| `diagramme-classes.puml` | Classes | Modèle du domaine JPA réel |
| `sequence-inscription.puml` | Séquence | `POST /api/v1/auth/register` |
| `sequence-connexion.puml` | Séquence | `POST /api/v1/auth/login` |
| `sequence-creer-lieu.puml` | Séquence | `POST /api/v1/places` |
| `sequence-ajouter-avis.puml` | Séquence | `POST /api/v1/reviews` |
| `sequence-gerer-favoris.puml` | Séquence | `/api/v1/users/{userId}/favorites` |

## Réel vs cible

Ce dossier ne contient que l'**état réel** (as-built) : chaque séquence décrit le code tel qu'il est
(`' Scénario réel : ...`). Les séquences **cibles** (état visé par les ADR, titres `Cible —`) vivent
dans [`../docs/design/sequences/`](../docs/design/sequences/) et ne sont pas dupliquées ici.

## Générer les images

Ouvrir un `.puml` avec l'extension PlantUML, ou utiliser la CLI (Java requis) :

```bash
# Récupérer le jar une fois
curl -L -o plantuml.jar https://github.com/plantuml/plantuml/releases/latest/download/plantuml.jar

# Vérifier et générer les images (Graphviz requis pour les diagrammes de classes et cas d'utilisation)
java -jar plantuml.jar -checkonly *.puml
java -jar plantuml.jar -tpng *.puml

# Alternative sans Graphviz
java -jar plantuml.jar -Playout=smetana -tpng *.puml
```

En cas d'erreur Graphviz (« Dot Executable ... not found »), utiliser `-Playout=smetana` ou installer Graphviz et configurer son chemin dans l'extension.

## Règle

Ne jamais commiter uniquement un export image. Si un PNG est publié, le `.puml`
correspondant doit être versionné dans le même commit.

## À synchroniser avec le code

- AuthZ : identité JWT, rôles/propriété et réponses `401/403/404`.
- API et données : DTO, pagination, favoris `/users/me`, contraintes et `ratingAvg`/`ratingCount` dérivés.
- Exploitation : probes Actuator si représentées.
