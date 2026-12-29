import { fireEvent, render, screen } from '@testing-library/react'
import { RouterProvider, createMemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import FournisseurAuthentification from '../authentification/FournisseurAuthentification'
import { ROLES, type Role } from '../authentification/roles'
import { creerSessionSimulee } from '../authentification/sessionSimulee'
import { ENTREES_MENU } from '../miseEnPage/entreesMenu'
import { simulerLargeur } from '../test/simulerLargeur'
import { routes } from './routes'

// Routeur en mémoire : il démarre sur l'adresse voulue, sans vrai navigateur.
// Par défaut la personne a tous les rôles, pour pouvoir ouvrir toutes les pages.
function afficherA(adresse: string, roles: Role[] = [...ROLES]) {
  simulerLargeur(1440)
  render(
    <FournisseurAuthentification session={creerSessionSimulee(roles)}>
      <RouterProvider router={createMemoryRouter(routes, { initialEntries: [adresse] })} />
    </FournisseurAuthentification>,
  )
}

const titre = (nom: string) => screen.queryByRole('heading', { level: 1, name: nom })
const rubriques = () => screen.getAllByRole('link').map((lien) => lien.textContent)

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

    expect(titre('Page introuvable')).not.toBeInTheDocument()
    expect(titre('Accès refusé')).not.toBeInTheDocument()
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

describe('droits par rôle', () => {
  it("l'apprenti ne voit que ses rubriques", () => {
    afficherA('/profil', ['APPRENTI'])

    expect(rubriques()).toEqual([
      'Mon emploi du temps',
      'Projets',
      'Réunions',
      'Mes appréciations',
      'Mon profil',
    ])
  })

  it("l'école ne voit jamais les projets", () => {
    afficherA('/profil', ['ECOLE'])

    expect(rubriques()).toEqual(['Apprentis', 'Mon profil'])
  })

  it('un cumul de rôles réunit les rubriques', () => {
    afficherA('/profil', ['CHEF_PROJET', 'MAITRE_APPRENTISSAGE'])

    expect(rubriques()).toEqual([
      'Projets',
      'Réunions',
      'Affectations à valider',
      'Apprentis',
      'Mon profil',
    ])
  })

  it("l'accueil mène à la page du rôle", () => {
    afficherA('/', ['RH'])

    expect(titre('Tableau de bord')).toBeInTheDocument()
  })

  // Aucune autre façon d'écrire l'adresse ne doit contourner le contrôle (%75 = « u »).
  it.each([
    '/admin/utilisateurs',
    '/Admin/Utilisateurs',
    '/admin/utilisateurs/12',
    '/admin/%75tilisateurs',
  ])(
    "refuse %s à l'apprenti",
    (adresse) => {
      afficherA(adresse, ['APPRENTI'])

      expect(titre('Accès refusé')).toBeInTheDocument()
    },
  )

  it('sans rôle connu, affiche accès refusé', () => {
    afficherA('/', [])

    expect(titre('Accès refusé')).toBeInTheDocument()
    expect(screen.getByText(/Aucun rôle n’est associé à votre compte/)).toBeInTheDocument()
    // Ce lien ramènerait ici : il ne servirait à rien.
    expect(screen.queryByRole('link', { name: 'Revenir à l’accueil' })).not.toBeInTheDocument()
  })
})
