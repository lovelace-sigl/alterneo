# Client React : Alternéo

Application web d'Alternéo : tous les écrans de la plate-forme vivent ici.
Le client parle uniquement à la passerelle d'API (`http://localhost:8080`),
jamais directement aux microservices.

## Prérequis

- **Node.js 24** : la version est fixée dans `.nvmrc`.
  Avec nvm : `nvm install` puis `nvm use`, depuis ce dossier.

## Démarrer

```bash
cd client
npm ci          # installe exactement les versions de package-lock.json
npm run dev     # http://localhost:5173
```

Le port 5173 est imposé (`strictPort`) : la passerelle (CORS) et Keycloak
n'acceptent que cette adresse. Si le port est occupé, le démarrage échoue
au lieu de changer de port en silence.

## Commandes

| Commande | Rôle |
|---|---|
| `npm run dev` | lance l'application en développement |
| `npm test` | lance les tests une fois (c'est ce que fait la CI) |
| `npm run test:watch` | relance les tests à chaque sauvegarde |
| `npm run coverage` | affiche la couverture de code (objectif : 70 %) |
| `npm run lint` | vérifie le code avec oxlint |
| `npm run build` | vérifie les types TypeScript puis construit l'application |

## Tests

Vitest et React Testing Library. Règle de l'équipe (page Confluence
« Stratégie de tests ») : **on teste ce que l'utilisateur voit**, pas l'état
interne d'un composant. On cherche les éléments par leur rôle et leur texte
(`getByRole`), comme le ferait un lecteur d'écran.

Un fichier de test se place à côté du composant : `App.tsx` et `App.test.tsx`.

## Intégration continue

Toute pull request qui modifie `client/` déclenche le job `build client` :
installation, lint, tests et build. Un échec rend `ci-success` rouge et
bloque la fusion.

## À venir

- la charte graphique (thème MUI, police, logo) et la mise en page commune
- la navigation (routes, pages « Introuvable » et « Accès refusé »)
- la connexion Keycloak (U01)
- les écrans métier, à commencer par P01 « Mon emploi du temps »
