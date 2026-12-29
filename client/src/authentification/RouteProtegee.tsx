import type { ReactNode } from 'react'
import { Navigate, matchPath, useLocation } from 'react-router'
import { ENTREES_MENU } from '../miseEnPage/entreesMenu'
import { aAcces } from './roles'
import { useSession } from './session'

// Renvoie vers « Accès refusé » si la rubrique ouverte n'est pas permise au rôle.
// Les droits sont écrits une seule fois, dans entreesMenu.ts.
export default function RouteProtegee({ children }: { children: ReactNode }) {
  const { roles } = useSession()
  const { pathname } = useLocation()

  // end: false → la rubrique /projets couvre aussi /projets/12.
  const rubrique = ENTREES_MENU.find(({ chemin }) =>
    matchPath({ path: chemin, end: false }, pathname),
  )

  // replace : le bouton « Précédent » ne ramène pas sur la page interdite.
  return aAcces(roles, rubrique?.roles) ? children : <Navigate to="/acces-refuse" replace />
}
