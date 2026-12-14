import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

// Vide la page après chaque test : sans cela, un test verrait encore ce
// qu'a affiché le test précédent (Vitest n'active pas ce nettoyage tout seul).
afterEach(() => {
  cleanup()
})
