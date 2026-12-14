import { RouterProvider, createBrowserRouter } from 'react-router'
import { routes } from './navigation/routes'

// Créé une seule fois, hors du composant : sinon le routeur serait recréé à chaque affichage.
const routeur = createBrowserRouter(routes)

function App() {
  return <RouterProvider router={routeur} />
}

export default App
