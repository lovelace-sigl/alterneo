import { createContext, useContext } from 'react'
import type { Role } from './roles'

// La personne connectée. Le reste de l'application n'utilise que cet objet :
// seul sessionKeycloak.ts sait que la connexion passe par Keycloak.
export interface Session {
  nom: string
  roles: Role[]
  lireJeton: () => Promise<string | null>
  deconnecter: () => void
}

export const ContexteSession = createContext<Session | null>(null)

export function useSession(): Session {
  const session = useContext(ContexteSession)
  if (!session) {
    throw new Error('useSession doit être utilisé dans FournisseurAuthentification')
  }
  return session
}
