import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import FournisseurAuthentification from '../authentification/FournisseurAuthentification'
import type { Role } from '../authentification/roles'
import { creerSessionSimulee } from '../authentification/sessionSimulee'
import { simulerLargeur } from '../test/simulerLargeur'
import MenuCompte from './MenuCompte'

function afficher(largeur: number, roles?: Role[]) {
  simulerLargeur(largeur)
  const session = { ...creerSessionSimulee(roles), deconnecter: vi.fn() }
  render(
    <FournisseurAuthentification session={session}>
      <MenuCompte />
    </FournisseurAuthentification>,
  )
  return session
}

describe('MenuCompte', () => {
  it('sur ordinateur, affiche le nom et le rôle', () => {
    afficher(1440)

    expect(screen.getByText('LM')).toBeInTheDocument()
    expect(screen.getByText('Léa Morel')).toBeInTheDocument()
    expect(screen.getByText('Apprenti')).toBeInTheDocument()
  })

  it('affiche tous les rôles de la personne', () => {
    afficher(1440, ['CHEF_PROJET', 'RH'])

    expect(screen.getByText('Chef de projet, Ressources humaines')).toBeInTheDocument()
  })

  it('sous 900 px, ne garde que les initiales, avec le nom et le rôle lus par les lecteurs d’écran', () => {
    afficher(375)

    expect(screen.queryByText('Léa Morel')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Mon compte : Léa Morel, Apprenti' })).toBeInTheDocument()
  })

  it('permet de se déconnecter', () => {
    const session = afficher(1440)

    fireEvent.click(screen.getByRole('button', { name: /Mon compte/ }))
    fireEvent.click(screen.getByRole('menuitem', { name: 'Se déconnecter' }))

    expect(session.deconnecter).toHaveBeenCalledOnce()
  })
})
