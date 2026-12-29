import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { CssBaseline, ThemeProvider } from '@mui/material'
import '@fontsource/atkinson-hyperlegible-next/400.css'
import '@fontsource/atkinson-hyperlegible-next/600.css'
import '@fontsource/atkinson-hyperlegible-next/700.css'
import theme from './theme/theme'
import App from './App.tsx'

// En local, la fausse API répond à la place du vrai service (voir src/mocks).
// Ce bloc n'existe pas dans le build de production.
// TODO(U01) : la retirer quand le client saura se connecter aux vraies routes.
if (import.meta.env.DEV) {
  const { network } = await import('virtual:msw')
  const { handlers } = await import('./mocks/handlers')
  network.configure({ handlers, onUnhandledFrame: 'bypass' })
  await network.enable()
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <App />
    </ThemeProvider>
  </StrictMode>,
)
