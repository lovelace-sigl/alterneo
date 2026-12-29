import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { serveur } from './mocks/serveur'

// Fausse API pour tous les tests. "error" fait échouer un test qui appelle
// une adresse que la fausse API ne connaît pas, au lieu de partir sur le réseau.
beforeAll(() => serveur.listen({ onUnhandledFrame: 'error' }))

// Vide la page après chaque test : sans cela, un test verrait encore ce
// qu'a affiché le test précédent (Vitest n'active pas ce nettoyage tout seul).
afterEach(() => {
  cleanup()
  serveur.resetHandlers()
})

afterAll(() => serveur.close())
