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

## Charte graphique et mise en page

- **Thème** : `src/theme/theme.ts`, qui lit `src/theme/tokens.json`, la source unique
  des couleurs, tailles et espacements (kit de la charte, issue #109).
  Pour changer une valeur, on la modifie d'abord dans le kit de la charte (#109),
  puis on recopie `tokens.json` et `theme.ts` ici, à l'identique.
  Aucune valeur n'est écrite dans un composant.
- **Dans un composant** : toujours passer par le thème, jamais de code couleur
  ni de largeur d'écran écrits en dur.
  ```tsx
  <Box sx={{ p: 2, bgcolor: 'background.paper', color: 'text.secondary' }} />
  const ordinateur = useMediaQuery(theme.breakpoints.up('md'), { noSsr: true })
  ```
- **Mise en page commune** : `src/miseEnPage/LayoutApplication.tsx`. Menu latéral
  fixe à partir de 900 px, tiroir ouvert par un bouton en dessous
  (règle n° 2 de `regles-responsive.md`, dans le kit de la charte).
- **Avant chaque PR qui touche un écran** : vérifier l'affichage à 320, 375, 768,
  1024 et 1440 px.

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

## Navigation

Les routes sont dans `src/navigation/routes.tsx`, une ligne par écran. Toutes les
pages s'affichent dans la mise en page commune.

Pour brancher ton écran, remplace la `PageProvisoire` de ta route par ton
composant (par exemple `<PageEmploiDuTemps />` pour P01).

Pour ajouter une rubrique au menu, ajoute-la dans `src/miseEnPage/entreesMenu.ts`
puis ajoute sa route dans `routes.tsx`. Si tu oublies la route, un test échoue.

Une adresse inconnue affiche la page introuvable, et `/acces-refuse` la page
accès refusé.

## Appeler l'API

Les appels passent par la passerelle (`http://localhost:8080` en local, ou la
valeur de `VITE_API_URL`). `src/api/lireJson.ts` fait l'appel et renvoie une
`ErreurApi` avec le code HTTP si la réponse n'est pas un succès.

`lireJson` ajoute le jeton de la personne connectée à chaque appel : un écran n'a
rien à faire pour ça.

`npm run dev` utilise une fausse API qui répond au format des vraies routes
(`src/mocks`). Les tests l'utilisent aussi : un test peut changer une réponse avec
`serveur.use(...)` pour simuler une liste vide ou une panne. La fausse API n'est pas
incluse dans le build de production.

## Connexion et droits (U01)

Le code est dans `src/authentification`. La session s'ouvre dans `main.tsx`, avant
l'affichage de la première page. Le jeton reste en mémoire, il n'est jamais écrit
dans le navigateur.

| Commande | Connexion | Données |
|---|---|---|
| `npm run dev` | simulée, sans Docker | fausse API |
| `npm run dev:reel` | Keycloak (`localhost:8180`) | passerelle (`localhost:8080`) |

Pour voir l'application avec un autre rôle : `VITE_ROLES=RH npm run dev`. Plusieurs
rôles se séparent par une virgule. La liste des rôles est dans `roles.ts`.

Pour lire la personne connectée dans un composant : `const { nom, roles } = useSession()`.

Les droits d'une rubrique s'écrivent dans `entreesMenu.ts`, avec `roles`. Ils servent
au menu et à l'adresse tapée à la main, y compris pour les pages en dessous
(`/projets/12`). Une page qui n'est sous aucune rubrique est ouverte à toute personne
connectée. Ces contrôles ne concernent que l'affichage : c'est l'API qui protège les
données.

`VITE_KEYCLOAK_URL` change l'adresse de Keycloak.

## Mon emploi du temps (P01)

L'écran est dans `src/emploiDuTemps`. Il lit les routes
`/api/apprentis/moi/calendrier` et `/api/apprentis/moi/examens` (contrat dans
l'issue #24) et les affiche avec FullCalendar : la semaine sur ordinateur, une
liste sur mobile. Le calendrier reprend les couleurs de la charte grâce au thème
en variables CSS (charte 1.2). La page n'est téléchargée qu'à son ouverture.

## À venir

- le branchement de P01 sur les vraies routes, puis les réunions et les jalons
