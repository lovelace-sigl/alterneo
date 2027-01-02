import type { Role } from './roles'
import type { Session } from './session'

// Session sans Keycloak, pour les tests et pour « npm run dev ».
// Elle n'a pas de jeton : la fausse API n'en demande pas.
export function creerSessionSimulee(roles: Role[] = ['APPRENTI']): Session {
  return {
    nom: 'Léa Morel',
    roles,
    lireJeton: async () => null,
    deconnecter: () => window.location.assign('/'),
  }
}
