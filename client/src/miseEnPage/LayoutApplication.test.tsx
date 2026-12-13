import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { simulerLargeur } from '../test/simulerLargeur'
import LayoutApplication from './LayoutApplication'
import { ENTREES_MENU } from './entreesMenu'

function afficher() {
  render(
    <LayoutApplication entrees={ENTREES_MENU}>
      <p>Contenu de la page</p>
    </LayoutApplication>,
  )
}

describe('LayoutApplication', () => {
  it('sur ordinateur, affiche le logo, le menu latéral et la page', () => {
    simulerLargeur(1440)
    afficher()

    expect(screen.getByRole('img', { name: 'Alternéo' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Menu principal' })).toBeInTheDocument()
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
})
