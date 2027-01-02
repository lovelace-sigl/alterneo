import Keycloak from 'keycloak-js'
import { rolesConnus } from './roles'
import type { Session } from './session'

// Le client « alterneo-front » est déclaré dans infra/keycloak/realm-alterneo.json.
const creerKeycloak = () =>
  new Keycloak({
    url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180',
    realm: 'alterneo',
    clientId: 'alterneo-front',
  })

// Durée de vie minimale du jeton, en secondes : en dessous, on le renouvelle avant l'appel.
const MARGE_JETON = 30

// Ouvre la session. Si personne n'est connecté, le navigateur part sur la page de
// connexion de Keycloak, puis revient ici.
// Le jeton reste en mémoire dans l'objet keycloak : il n'est jamais écrit dans le
// navigateur (localStorage), où un script malveillant pourrait le lire.
export async function ouvrirSessionKeycloak(keycloak: Keycloak = creerKeycloak()): Promise<Session> {
  await keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })

  const contenu = keycloak.tokenParsed
  return {
    nom: contenu?.name ?? contenu?.preferred_username ?? '',
    roles: rolesConnus(contenu?.realm_access?.roles),
    lireJeton: async () => {
      // Si la session est finie, keycloak-js renvoie lui-même vers la page de connexion.
      await keycloak.updateToken(MARGE_JETON)
      return keycloak.token ?? null
    },
    deconnecter: () => {
      void keycloak.logout({ redirectUri: `${window.location.origin}/` })
    },
  }
}
