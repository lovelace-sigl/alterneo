import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import FournisseurAuthentification from '../authentification/FournisseurAuthentification'
import { creerSessionSimulee } from '../authentification/sessionSimulee'
import { simulerLargeur } from '../test/simulerLargeur'
import LayoutApplication from './LayoutApplication'
import { ENTREES_MENU } from './entreesMenu'

function afficher() {
  // NavLink ne marche qu'à l'intérieur d'un routeur : MemoryRouter en fournit un pour le test.
  render(
    <FournisseurAuthentification session={creerSessionSimulee()}>
      <MemoryRouter>
        <LayoutApplication entrees={ENTREES_MENU}>
          <p>Contenu de la page</p>
        </LayoutApplication>
      </MemoryRouter>
    </FournisseurAuthentification>,
  )
}

describe('LayoutApplication', () => {
  it('sur ordinateur, affiche le logo, le menu latéral et la page', () => {
    simulerLargeur(1440)
    afficher()

    expect(screen.getByRole('img', { name: 'Alternéo' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Menu principal' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Mon compte/ })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Mon emploi du temps' })).toHaveAttribute(
      'href',
      '/emploi-du-temps',
    )
    expect(screen.getByText('Contenu de la page')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Ouvrir le menu' })).not.toBeInTheDocument()
  })

  it('sous 900 px, le menu est replié et s’ouvre avec le bouton', () => {
    simulerLargeur(375)
    afficher()

    expect(screen.queryByRole('navigation', { name: 'Menu principal' })).not.toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: 'Ouvrir le menu' }))

    expect(screen.getByRole('navigation', { name: 'Menu principal' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Mon profil' })).toBeInTheDocument()
  })

  it('sous 900 px, le tiroir se referme après un clic sur une rubrique', () => {
    simulerLargeur(375)
    afficher()
    const boutonMenu = screen.getByRole('button', { name: 'Ouvrir le menu' })

    fireEvent.click(boutonMenu)
    fireEvent.click(screen.getByRole('link', { name: 'Projets' }))

    // La page ne se recharge plus, donc le tiroir ne se ferme pas tout seul.
    expect(boutonMenu).toHaveAttribute('aria-expanded', 'false')
  })
})
