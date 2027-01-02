import { HttpResponse, http } from 'msw/http'
import { afterEach, describe, expect, it } from 'vitest'
import { serveur } from '../mocks/serveur'
import { URL_API, brancherJeton, lireJson } from './lireJson'

// Route d'essai : elle renvoie l'en-tête Authorization qu'elle a reçu.
function repondreAvecLeJetonRecu() {
  serveur.use(
    http.get(`${URL_API}/api/essai`, ({ request }) =>
      HttpResponse.json({ recu: request.headers.get('Authorization') }),
    ),
  )
}

describe('lireJson', () => {
  afterEach(() => brancherJeton(async () => null))

  it('envoie le jeton à la passerelle', async () => {
    repondreAvecLeJetonRecu()
    brancherJeton(async () => 'abc')

    expect(await lireJson('/api/essai')).toEqual({ recu: 'Bearer abc' })
  })

  it("n'envoie pas d'en-tête quand il n'y a pas de jeton", async () => {
    repondreAvecLeJetonRecu()

    expect(await lireJson('/api/essai')).toEqual({ recu: null })
  })

  it('donne le code HTTP quand la passerelle refuse', async () => {
    serveur.use(http.get(`${URL_API}/api/essai`, () => new HttpResponse(null, { status: 401 })))

    await expect(lireJson('/api/essai')).rejects.toMatchObject({ statut: 401 })
  })
})
