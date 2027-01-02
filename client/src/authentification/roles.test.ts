import { describe, expect, it } from 'vitest'
import { aAcces, pageArrivee, rolesConnus } from './roles'

describe('rolesConnus', () => {
  it('écarte les rôles techniques de Keycloak', () => {
    expect(rolesConnus(['offline_access', 'default-roles-alterneo', 'RH'])).toEqual(['RH'])
  })

  it('donne une liste vide quand le jeton ne contient aucun rôle', () => {
    expect(rolesConnus(undefined)).toEqual([])
  })
})

describe('pageArrivee', () => {
  // Tableau de la rubrique 1.6 du dossier.
  it.each([
    ['APPRENTI', '/emploi-du-temps'],
    ['CHEF_PROJET', '/projets'],
    ['COLLABORATEUR', '/projets'],
    ['MAITRE_APPRENTISSAGE', '/apprentis'],
    ['ECOLE', '/apprentis'],
    ['RH', '/tableau-de-bord'],
    ['DIRECTION', '/tableau-de-bord'],
    ['ADMIN', '/admin/utilisateurs'],
  ])('%s arrive sur %s', (role, page) => {
    expect(pageArrivee(rolesConnus([role]))).toBe(page)
  })

  it('avec plusieurs rôles, choisit le premier du tableau, quel que soit l’ordre du jeton', () => {
    expect(pageArrivee(rolesConnus(['MAITRE_APPRENTISSAGE', 'CHEF_PROJET']))).toBe('/projets')
  })

  it('sans rôle, mène à la page accès refusé', () => {
    expect(pageArrivee([])).toBe('/acces-refuse')
  })
})

describe('aAcces', () => {
  it('ouvre une page si un seul des rôles suffit', () => {
    expect(aAcces(['CHEF_PROJET', 'RH'], ['RH', 'ADMIN'])).toBe(true)
  })

  it('refuse une page réservée à un autre rôle', () => {
    expect(aAcces(['RH'], ['ADMIN'])).toBe(false)
  })

  it('ouvre à tous une page sans restriction', () => {
    expect(aAcces([], undefined)).toBe(true)
  })
})
