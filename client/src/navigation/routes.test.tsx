import { fireEvent, render, screen } from '@testing-library/react'
import { RouterProvider, createMemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import { ENTREES_MENU } from '../miseEnPage/entreesMenu'
import { simulerLargeur } from '../test/simulerLargeur'
import { routes } from './routes'

// Routeur en mémoire : il démarre sur l'adresse voulue, sans vrai navigateur.
function afficherA(adresse: string) {
  simulerLargeur(1440)
  render(<RouterProvider router={createMemoryRouter(routes, { initialEntries: [adresse] })} />)
}

describe('routes', () => {
  it('affiche la page de la rubrique et la marque comme courante dans le menu', () => {
    afficherA('/projets')

    expect(screen.getByRole('heading', { level: 1, name: 'Projets' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Projets' })).toHaveAttribute('aria-current', 'page')
  })

  it('change de page au clic sur une rubrique, sans recharger', () => {
    afficherA('/projets')

    fireEvent.click(screen.getByRole('link', { name: 'Réunions' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Réunions' })).toBeInTheDocument()
  })

  // Un test par rubrique du menu : il échoue si on ajoute une rubrique sans sa route.
  it.each(ENTREES_MENU)('$libelle a une route ($chemin)', ({ chemin }) => {
    afficherA(chemin)

    expect(screen.queryByRole('heading', { name: 'Page introuvable' })).not.toBeInTheDocument()
  })

  it('affiche la page introuvable pour une adresse inconnue', () => {
    afficherA('/adresse-inconnue')

    expect(screen.getByRole('heading', { level: 1, name: 'Page introuvable' })).toBeInTheDocument()
  })

  it('affiche la page accès refusé', () => {
    afficherA('/acces-refuse')

    expect(screen.getByRole('heading', { level: 1, name: 'Accès refusé' })).toBeInTheDocument()
  })
})
