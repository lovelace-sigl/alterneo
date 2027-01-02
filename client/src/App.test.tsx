import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'
import FournisseurAuthentification from './authentification/FournisseurAuthentification'
import { creerSessionSimulee } from './authentification/sessionSimulee'

describe('App', () => {
  it("ouvre l'écran de travail de la personne connectée", () => {
    render(
      <FournisseurAuthentification session={creerSessionSimulee(['RH'])}>
        <App />
      </FournisseurAuthentification>,
    )

    expect(screen.getByRole('heading', { level: 1, name: 'Tableau de bord' })).toBeInTheDocument()
  })
})
