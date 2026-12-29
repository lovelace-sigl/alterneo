import { StrictMode, type ReactNode } from 'react'
import { createRoot } from 'react-dom/client'
import { CssBaseline, ThemeProvider } from '@mui/material'
import '@fontsource/atkinson-hyperlegible-next/400.css'
import '@fontsource/atkinson-hyperlegible-next/600.css'
import '@fontsource/atkinson-hyperlegible-next/700.css'
import theme from './theme/theme'
import { brancherJeton } from './api/lireJson'
import FournisseurAuthentification from './authentification/FournisseurAuthentification'
import { rolesConnus } from './authentification/roles'
import type { Session } from './authentification/session'
import { ouvrirSessionKeycloak } from './authentification/sessionKeycloak'
import PageConnexionImpossible from './pages/PageConnexionImpossible'

const racine = createRoot(document.getElementById('root')!)

function afficher(contenu: ReactNode) {
  racine.render(
    <StrictMode>
      <ThemeProvider theme={theme}>
        <CssBaseline />
        {contenu}
      </ThemeProvider>
    </StrictMode>,
  )
}

// Pour « npm run dev » : une fausse API et une session simulée, donc ni Docker ni Keycloak.
async function ouvrirSessionSimulee(): Promise<Session> {
  const { network } = await import('virtual:msw')
  const { handlers } = await import('./mocks/handlers')
  network.configure({ handlers, onUnhandledFrame: 'bypass' })
  await network.enable()

  // VITE_ROLES choisit les rôles, par exemple : VITE_ROLES=RH npm run dev
  const { creerSessionSimulee } = await import('./authentification/sessionSimulee')
  const roles: string | undefined = import.meta.env.VITE_ROLES
  return creerSessionSimulee(roles === undefined ? undefined : rolesConnus(roles.split(/\s*,\s*/)))
}

// La session s'ouvre avant d'afficher l'application : aucune page n'est visible sans connexion.
async function demarrer() {
  // DEV est faux dans le build de production : la simulation n'y est jamais incluse.
  const simulation = import.meta.env.DEV && import.meta.env.MODE === 'development'
  const session = simulation ? await ouvrirSessionSimulee() : await ouvrirSessionKeycloak()
  brancherJeton(session.lireJeton)

  // App est chargée seulement ici, car elle lit l'adresse de la page dès son import. Avant,
  // l'adresse contient encore le code de connexion ajouté par Keycloak.
  const { default: App } = await import('./App')
  afficher(
    <FournisseurAuthentification session={session}>
      <App />
    </FournisseurAuthentification>,
  )
}

demarrer().catch((erreur: unknown) => {
  console.error('Ouverture de la session impossible', erreur)
  afficher(<PageConnexionImpossible reessayer={() => window.location.reload()} />)
})
