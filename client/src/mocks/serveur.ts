import { setupServer } from 'msw/node'
import { handlers } from './handlers'

// Fausse API pour les tests. Un test peut changer une réponse avec serveur.use(...).
export const serveur = setupServer(...handlers)
