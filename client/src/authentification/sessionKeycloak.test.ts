import type Keycloak from 'keycloak-js'
import { describe, expect, it, vi } from 'vitest'
import { ouvrirSessionKeycloak } from './sessionKeycloak'

// Faux Keycloak : seulement ce que notre code utilise.
function fauxKeycloak(jetonLu: Record<string, unknown> = {}) {
  return {
    init: vi.fn().mockResolvedValue(true),
    updateToken: vi.fn().mockResolvedValue(true),
    login: vi.fn(),
    logout: vi.fn(),
    token: 'abc',
    tokenParsed: jetonLu,
  }
}

const ouvrir = (faux: ReturnType<typeof fauxKeycloak>) =>
  ouvrirSessionKeycloak(faux as unknown as Keycloak)

describe('ouvrirSessionKeycloak', () => {
  it('exige la connexion, avec PKCE', async () => {
    const keycloak = fauxKeycloak()
    await ouvrir(keycloak)

    expect(keycloak.init).toHaveBeenCalledWith(
      expect.objectContaining({ onLoad: 'login-required', pkceMethod: 'S256' }),
    )
  })

  it('lit le nom et les rôles dans le jeton', async () => {
    const session = await ouvrir(
      fauxKeycloak({ name: 'Léa Morel', realm_access: { roles: ['offline_access', 'APPRENTI'] } }),
    )

    expect(session.nom).toBe('Léa Morel')
    expect(session.roles).toEqual(['APPRENTI'])
  })

  it("utilise l'identifiant quand le compte n'a pas de nom", async () => {
    const session = await ouvrir(fauxKeycloak({ preferred_username: 'lmorel' }))

    expect(session.nom).toBe('lmorel')
    expect(session.roles).toEqual([])
  })

  it('renouvelle le jeton avant de le donner', async () => {
    const keycloak = fauxKeycloak()
    keycloak.updateToken.mockImplementation(async () => {
      keycloak.token = 'nouveau'
      return true
    })
    const session = await ouvrir(keycloak)

    expect(await session.lireJeton()).toBe('nouveau')
    expect(keycloak.updateToken).toHaveBeenCalledWith(30)
  })

  it("laisse remonter l'erreur si le renouvellement échoue", async () => {
    const keycloak = fauxKeycloak()
    const session = await ouvrir(keycloak)
    keycloak.updateToken.mockRejectedValue(new Error('réseau coupé'))

    await expect(session.lireJeton()).rejects.toThrow('réseau coupé')
    expect(keycloak.login).not.toHaveBeenCalled()
  })

  it("se déconnecte en revenant à l'accueil", async () => {
    const keycloak = fauxKeycloak()
    const session = await ouvrir(keycloak)
    session.deconnecter()

    expect(keycloak.logout).toHaveBeenCalledWith({ redirectUri: `${window.location.origin}/` })
  })
})
