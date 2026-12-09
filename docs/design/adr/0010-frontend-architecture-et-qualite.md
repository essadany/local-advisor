# ADR 0010 — Architecture frontend et qualité

- **Statut** : Proposé
- **Date** : 2026-11-14
- **Décideurs** : Équipe LocalAdvisor

## Contexte

Le frontend Vue 3/Pinia/TS contient des mockups, des gardes basées sur `localStorage`, des stores Pinia avec `ref` dans `state()` (anti-pattern), et peu de tests.

## Décision

- **Composants** : `<script setup lang="ts">`, props typées, pas de `any`.
- **Stores** : Pinia setup stores ; état async normalisé `data/loading/error`; pas de `ref` dans option state.
- **Auth** : source de vérité unique ; token localStorage = compromis documenté (XSS) jusqu'à stratégie plus robuste; guards router basés sur état auth + claims validés, pas sur `isAdmin` local inventé.
- **API** : client typé aligné OpenAPI/contrat; gestion enveloppe d'erreur `{error:{code,message,...}}`.
- **UI** : loading, empty, error, success pour chaque vue distante ; pas de features fantômes présentées comme livrées.
- **Tests** : Vitest + Vue Test Utils pour stores/composants critiques ; Playwright pour les smoke E2E des parcours clés (migration depuis Cypress).
- **Scripts CI** : `lint:check` (sans `--fix`) et `test:unit:ci` (`vitest run`).

## Conséquences

- Refactor progressif des vues mockées et guards.
- Alignement nécessaire avec contrats API paginés/DTO.

## Déclencheurs de réévaluation

- SSR/Nuxt, design system partagé, auth cookie HttpOnly/BFF, montée complexité.
